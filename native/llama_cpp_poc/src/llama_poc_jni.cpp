#include <jni.h>
#include <llama.h>

#include <algorithm>
#include <atomic>
#include <cstdint>
#include <fstream>
#include <limits>
#include <memory>
#include <mutex>
#include <stdexcept>
#include <string>
#include <unordered_map>
#include <vector>

namespace {
struct ModelSession {
    llama_model * model = nullptr;
    llama_context * context = nullptr;
    const llama_vocab * vocab = nullptr;
    std::mutex generation_mutex;
    std::atomic<bool> cancelled{false};

    void release() {
        if (context) { llama_free(context); context = nullptr; }
        if (model) { llama_model_free(model); model = nullptr; }
        vocab = nullptr;
    }
    ~ModelSession() { release(); }
};

std::mutex g_sessions_mutex;
std::unordered_map<jlong, std::shared_ptr<ModelSession>> g_sessions;
std::atomic<jlong> g_next_handle{1};
std::once_flag g_backend_init;

class CancelledError final : public std::runtime_error {
public:
    CancelledError() : std::runtime_error("Inference cancelled.") {}
};

void throw_java(JNIEnv * env, const char * class_name, const std::string & message) {
    if (env->ExceptionCheck()) return;
    jclass type = env->FindClass(class_name);
    if (type) {
        env->ThrowNew(type, message.c_str());
        env->DeleteLocalRef(type);
    }
}

void append_utf8(std::string & out, uint32_t cp) {
    if (cp <= 0x7f) out.push_back(static_cast<char>(cp));
    else if (cp <= 0x7ff) {
        out.push_back(static_cast<char>(0xc0 | (cp >> 6)));
        out.push_back(static_cast<char>(0x80 | (cp & 0x3f)));
    } else if (cp <= 0xffff) {
        out.push_back(static_cast<char>(0xe0 | (cp >> 12)));
        out.push_back(static_cast<char>(0x80 | ((cp >> 6) & 0x3f)));
        out.push_back(static_cast<char>(0x80 | (cp & 0x3f)));
    } else {
        out.push_back(static_cast<char>(0xf0 | (cp >> 18)));
        out.push_back(static_cast<char>(0x80 | ((cp >> 12) & 0x3f)));
        out.push_back(static_cast<char>(0x80 | ((cp >> 6) & 0x3f)));
        out.push_back(static_cast<char>(0x80 | (cp & 0x3f)));
    }
}

std::string java_to_utf8(JNIEnv * env, jstring value) {
    if (!value) return {};
    const jsize length = env->GetStringLength(value);
    const jchar * chars = env->GetStringChars(value, nullptr);
    if (!chars) return {};
    std::string out;
    out.reserve(static_cast<size_t>(length) * 3);
    for (jsize i = 0; i < length; ++i) {
        uint32_t cp = chars[i];
        if (cp >= 0xd800 && cp <= 0xdbff) {
            if (i + 1 < length && chars[i + 1] >= 0xdc00 && chars[i + 1] <= 0xdfff) {
                cp = 0x10000 + (((cp - 0xd800) << 10) | (chars[++i] - 0xdc00));
            } else cp = 0xfffd;
        } else if (cp >= 0xdc00 && cp <= 0xdfff) cp = 0xfffd;
        append_utf8(out, cp);
    }
    env->ReleaseStringChars(value, chars);
    return out;
}

void append_utf16(std::vector<jchar> & out, uint32_t cp) {
    if (cp <= 0xffff) out.push_back(static_cast<jchar>(cp));
    else {
        cp -= 0x10000;
        out.push_back(static_cast<jchar>(0xd800 + (cp >> 10)));
        out.push_back(static_cast<jchar>(0xdc00 + (cp & 0x3ff)));
    }
}

jstring utf8_to_java(JNIEnv * env, const std::string & value) {
    std::vector<jchar> out;
    out.reserve(value.size());
    size_t i = 0;
    while (i < value.size()) {
        const auto lead = static_cast<unsigned char>(value[i]);
        uint32_t cp = 0xfffd;
        size_t width = 1;
        if (lead <= 0x7f) cp = lead;
        else if (lead >= 0xc2 && lead <= 0xdf && i + 1 < value.size()) {
            const auto b1 = static_cast<unsigned char>(value[i + 1]);
            if ((b1 & 0xc0) == 0x80) {
                cp = ((lead & 0x1f) << 6) | (b1 & 0x3f); width = 2;
            }
        } else if (lead >= 0xe0 && lead <= 0xef && i + 2 < value.size()) {
            const auto b1 = static_cast<unsigned char>(value[i + 1]);
            const auto b2 = static_cast<unsigned char>(value[i + 2]);
            const bool valid = (b1 & 0xc0) == 0x80 && (b2 & 0xc0) == 0x80 &&
                !(lead == 0xe0 && b1 < 0xa0) && !(lead == 0xed && b1 >= 0xa0);
            if (valid) {
                cp = ((lead & 0x0f) << 12) | ((b1 & 0x3f) << 6) | (b2 & 0x3f);
                width = 3;
            }
        } else if (lead >= 0xf0 && lead <= 0xf4 && i + 3 < value.size()) {
            const auto b1 = static_cast<unsigned char>(value[i + 1]);
            const auto b2 = static_cast<unsigned char>(value[i + 2]);
            const auto b3 = static_cast<unsigned char>(value[i + 3]);
            const bool valid = (b1 & 0xc0) == 0x80 && (b2 & 0xc0) == 0x80 &&
                (b3 & 0xc0) == 0x80 && !(lead == 0xf0 && b1 < 0x90) &&
                !(lead == 0xf4 && b1 > 0x8f);
            if (valid) {
                cp = ((lead & 0x07) << 18) | ((b1 & 0x3f) << 12) |
                    ((b2 & 0x3f) << 6) | (b3 & 0x3f);
                width = 4;
            }
        }
        append_utf16(out, cp);
        i += width;
    }
    if (out.size() > static_cast<size_t>(std::numeric_limits<jsize>::max())) {
        throw_java(env, "java/lang/IllegalStateException", "Generated text is too large for JNI.");
        return nullptr;
    }
    return env->NewString(out.empty() ? nullptr : out.data(), static_cast<jsize>(out.size()));
}

std::shared_ptr<ModelSession> find_session(jlong handle) {
    std::lock_guard<std::mutex> lock(g_sessions_mutex);
    const auto it = g_sessions.find(handle);
    return it == g_sessions.end() ? nullptr : it->second;
}

bool abort_if_cancelled(void * data) {
    const auto * session = static_cast<const ModelSession *>(data);
    return session == nullptr || session->cancelled.load(std::memory_order_relaxed);
}

void initialize_backend() {
    std::call_once(g_backend_init, [] { llama_backend_init(); });
}

void check_cancelled(const ModelSession & session) {
    if (session.cancelled.load(std::memory_order_relaxed)) throw CancelledError();
}
} // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_jarvis_poc_NativeLlamaEngine_nativeVersion(JNIEnv * env, jobject) {
    const char * version = llama_version();
    return env->NewStringUTF(version ? version : "unknown");
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_example_jarvis_poc_NativeLlamaEngine_nativeLoad(
    JNIEnv * env, jobject, jstring path_value, jint context_tokens, jint thread_count
) {
    try {
        const std::string path = java_to_utf8(env, path_value);
        if (env->ExceptionCheck()) return 0;
        if (path.empty() || path.find('\0') != std::string::npos || path.front() != '/') {
            throw std::invalid_argument("Model path must be an absolute local file path.");
        }
        if (path.size() < 5 || path.compare(path.size() - 5, 5, ".gguf") != 0) {
            throw std::invalid_argument("This PoC accepts GGUF model files only.");
        }
        if (context_tokens < 128 || context_tokens > 32768) {
            throw std::invalid_argument("context_tokens must be between 128 and 32768.");
        }
        if (thread_count < 1 || thread_count > 16) {
            throw std::invalid_argument("thread_count must be between 1 and 16.");
        }

        std::ifstream file(path.c_str(), std::ios::binary);
        if (!file.good()) throw std::invalid_argument("Model file is not readable.");
        file.seekg(0, std::ios::end);
        if (file.tellg() <= std::streampos(0)) throw std::invalid_argument("Model file is empty.");
        file.close();

        initialize_backend();
        auto session = std::make_shared<ModelSession>();
        llama_model_params model_params = llama_model_default_params();
        model_params.n_gpu_layers = 0;
        model_params.split_mode = LLAMA_SPLIT_MODE_NONE;
        model_params.load_mode = LLAMA_LOAD_MODE_MMAP;
        session->model = llama_model_load_from_file(path.c_str(), model_params);
        if (!session->model) throw std::runtime_error("llama.cpp could not load the GGUF model.");

        llama_context_params params = llama_context_default_params();
        params.n_ctx = static_cast<uint32_t>(context_tokens);
        params.n_batch = std::min<uint32_t>(params.n_ctx, 128);
        params.n_ubatch = std::min<uint32_t>(params.n_ctx, 128);
        params.n_seq_max = 1;
        params.n_threads = thread_count;
        params.n_threads_batch = thread_count;
        params.abort_callback = abort_if_cancelled;
        params.abort_callback_data = session.get();
        session->context = llama_init_from_model(session->model, params);
        if (!session->context) throw std::runtime_error("llama.cpp could not create the inference context.");
        session->vocab = llama_model_get_vocab(session->model);
        if (!session->vocab) throw std::runtime_error("llama.cpp did not expose a model vocabulary.");

        const jlong handle = g_next_handle.fetch_add(1, std::memory_order_relaxed);
        if (handle <= 0) throw std::runtime_error("Native model handle space is exhausted.");
        {
            std::lock_guard<std::mutex> lock(g_sessions_mutex);
            g_sessions.emplace(handle, session);
        }
        return handle;
    } catch (const std::invalid_argument & error) {
        throw_java(env, "java/lang/IllegalArgumentException", error.what());
    } catch (const std::exception & error) {
        throw_java(env, "java/lang/IllegalStateException", error.what());
    }
    return 0;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_jarvis_poc_NativeLlamaEngine_nativeGenerate(
    JNIEnv * env, jobject, jlong handle, jstring prompt_value, jint max_tokens,
    jfloat temperature, jint top_k, jfloat top_p, jint seed
) {
    try {
        const auto session = find_session(handle);
        if (!session) throw std::invalid_argument("Unknown or unloaded native model handle.");
        const std::string prompt = java_to_utf8(env, prompt_value);
        if (env->ExceptionCheck()) return nullptr;
        if (prompt.empty() || prompt.size() > 262144) {
            throw std::invalid_argument("Prompt must contain 1 to 262144 UTF-8 bytes.");
        }
        if (max_tokens < 1 || max_tokens > 1024) throw std::invalid_argument("max_tokens must be 1..1024.");
        if (temperature < 0.0f || temperature > 2.0f) throw std::invalid_argument("temperature must be 0..2.");
        if (top_k < 1 || top_k > 256) throw std::invalid_argument("top_k must be 1..256.");
        if (top_p <= 0.0f || top_p > 1.0f) throw std::invalid_argument("top_p must be in (0, 1].");

        std::lock_guard<std::mutex> generation_lock(session->generation_mutex);
        if (!session->context || !session->vocab) {
            throw std::invalid_argument("Native model session has been unloaded.");
        }
        session->cancelled.store(false, std::memory_order_relaxed);
        llama_memory_clear(llama_get_memory(session->context), true);

        const int32_t prompt_bytes = static_cast<int32_t>(prompt.size());
        int32_t capacity = llama_tokenize(
            session->vocab, prompt.c_str(), prompt_bytes, nullptr, 0, true, false
        );
        if (capacity == std::numeric_limits<int32_t>::min()) throw std::runtime_error("Prompt tokenization overflowed.");
        if (capacity < 0) capacity = -capacity;
        if (capacity < 1) throw std::invalid_argument("Prompt produced no model tokens.");

        std::vector<llama_token> tokens(static_cast<size_t>(capacity));
        const int32_t token_count = llama_tokenize(
            session->vocab, prompt.c_str(), prompt_bytes, tokens.data(), capacity, true, false
        );
        if (token_count < 1) throw std::runtime_error("Prompt tokenization failed.");
        tokens.resize(static_cast<size_t>(token_count));

        const uint64_t requested = static_cast<uint64_t>(token_count) + static_cast<uint64_t>(max_tokens);
        if (requested > llama_n_ctx(session->context)) {
            throw std::invalid_argument("Prompt plus max_tokens exceeds the loaded context budget.");
        }

        llama_batch prompt_batch = llama_batch_get_one(tokens.data(), token_count);
        if (llama_decode(session->context, prompt_batch) != 0) {
            check_cancelled(*session);
            throw std::runtime_error("llama.cpp failed while evaluating the prompt.");
        }

        llama_sampler * chain = llama_sampler_chain_init(llama_sampler_chain_default_params());
        if (!chain) throw std::runtime_error("Could not allocate the sampler chain.");
        std::unique_ptr<llama_sampler, decltype(&llama_sampler_free)> sampler(chain, &llama_sampler_free);

        llama_sampler * top_k_sampler = llama_sampler_init_top_k(top_k);
        llama_sampler * top_p_sampler = llama_sampler_init_top_p(top_p, 1);
        llama_sampler * temp_sampler = llama_sampler_init_temp(temperature);
        llama_sampler * dist_sampler = llama_sampler_init_dist(static_cast<uint32_t>(seed));
        if (!top_k_sampler || !top_p_sampler || !temp_sampler || !dist_sampler) {
            if (top_k_sampler) llama_sampler_free(top_k_sampler);
            if (top_p_sampler) llama_sampler_free(top_p_sampler);
            if (temp_sampler) llama_sampler_free(temp_sampler);
            if (dist_sampler) llama_sampler_free(dist_sampler);
            throw std::runtime_error("Could not allocate token samplers.");
        }
        llama_sampler_chain_add(sampler.get(), top_k_sampler);
        llama_sampler_chain_add(sampler.get(), top_p_sampler);
        llama_sampler_chain_add(sampler.get(), temp_sampler);
        llama_sampler_chain_add(sampler.get(), dist_sampler);

        std::string output;
        for (jint i = 0; i < max_tokens; ++i) {
            check_cancelled(*session);
            llama_token token = llama_sampler_sample(sampler.get(), session->context, -1);
            if (llama_vocab_is_eog(session->vocab, token)) break;

            char small_piece[256];
            int32_t piece_size = llama_token_to_piece(
                session->vocab, token, small_piece, sizeof(small_piece), 0, false
            );
            if (piece_size < 0) {
                if (piece_size == std::numeric_limits<int32_t>::min()) {
                    throw std::runtime_error("Token piece size overflowed.");
                }
                std::vector<char> piece(static_cast<size_t>(-piece_size));
                piece_size = llama_token_to_piece(
                    session->vocab, token, piece.data(), static_cast<int32_t>(piece.size()), 0, false
                );
                if (piece_size < 0) throw std::runtime_error("Could not decode a generated token piece.");
                output.append(piece.data(), static_cast<size_t>(piece_size));
            } else if (piece_size > 0) {
                output.append(small_piece, static_cast<size_t>(piece_size));
            }

            llama_batch batch = llama_batch_get_one(&token, 1);
            if (llama_decode(session->context, batch) != 0) {
                check_cancelled(*session);
                throw std::runtime_error("llama.cpp failed while decoding a generated token.");
            }
        }
        check_cancelled(*session);
        return utf8_to_java(env, output);
    } catch (const CancelledError & error) {
        throw_java(env, "java/util/concurrent/CancellationException", error.what());
    } catch (const std::invalid_argument & error) {
        throw_java(env, "java/lang/IllegalArgumentException", error.what());
    } catch (const std::exception & error) {
        throw_java(env, "java/lang/IllegalStateException", error.what());
    }
    return nullptr;
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_jarvis_poc_NativeLlamaEngine_nativeCancel(JNIEnv *, jobject, jlong handle) {
    const auto session = find_session(handle);
    if (session) session->cancelled.store(true, std::memory_order_relaxed);
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_jarvis_poc_NativeLlamaEngine_nativeUnload(JNIEnv *, jobject, jlong handle) {
    std::shared_ptr<ModelSession> session;
    {
        std::lock_guard<std::mutex> lock(g_sessions_mutex);
        const auto it = g_sessions.find(handle);
        if (it == g_sessions.end()) return;
        session = it->second;
        g_sessions.erase(it);
    }
    session->cancelled.store(true, std::memory_order_relaxed);
    std::lock_guard<std::mutex> generation_lock(session->generation_mutex);
    session->release();
}
