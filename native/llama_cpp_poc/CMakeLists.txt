cmake_minimum_required(VERSION 3.22.1)

project(JarvisLlamaCppApi24Poc LANGUAGES C CXX)

include(FetchContent)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# Build only the runtime library required by the compile-only JNI probe.
set(LLAMA_BUILD_IS_DEV OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_UI OFF CACHE BOOL "" FORCE)

# CPU-only Android baseline; optional acceleration and network helpers stay off.
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
set(LLAMA_OPENSSL OFF CACHE BOOL "" FORCE)

set(JARVIS_LLAMA_CPP_COMMIT
    "4d2408eae12dd2c937c6ee5d3325f2fcbcd9b009"
    CACHE STRING "Exact llama.cpp source commit for the isolated PoC")

FetchContent_Declare(
    llama_cpp
    GIT_REPOSITORY https://github.com/ggml-org/llama.cpp.git
    GIT_TAG ${JARVIS_LLAMA_CPP_COMMIT}
    GIT_SHALLOW FALSE
    GIT_PROGRESS TRUE
)

FetchContent_MakeAvailable(llama_cpp)

if(NOT TARGET llama)
    message(FATAL_ERROR "Pinned llama.cpp checkout did not define target 'llama'")
endif()

add_library(jarvis_llama_cpp_poc SHARED
    src/llama_poc_jni.cpp
)

target_include_directories(jarvis_llama_cpp_poc
    PRIVATE "${llama_cpp_SOURCE_DIR}/include"
)

target_compile_features(jarvis_llama_cpp_poc PRIVATE cxx_std_17)
target_link_libraries(jarvis_llama_cpp_poc PRIVATE llama)

set_target_properties(jarvis_llama_cpp_poc PROPERTIES
    OUTPUT_NAME "jarvis_llama_cpp_poc"
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN YES
)
