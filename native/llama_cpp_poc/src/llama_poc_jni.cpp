#include <jni.h>
#include <llama.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_jarvis_poc_NativeProbe_nativeLlamaVersion(
    JNIEnv *env,
    jclass /* clazz */
) {
    // Compile/link probe only: no model path, weights, tokenizer, or inference.
    llama_backend_init();
    const char *version = llama_version();
    jstring result = env->NewStringUTF(version != nullptr ? version : "unknown");
    llama_backend_free();
    return result;
}
