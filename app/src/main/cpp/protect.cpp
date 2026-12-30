#include <jni.h>
#include <string>
#include <vector>
#include <android/log.h>
#include <android/asset_manager.h>
#include <android/asset_manager_jni.h>
#include <zlib.h>
#include <cstring>
#include <cstdlib>

#define TAG "ZC"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static const unsigned char KEY[32] = {
    0x5a,0x65,0x73,0x74,0x79,0x43,0x72,0x61,
    0x66,0x74,0x23,0x39,0x30,0x30,0x32,0x31,
    0x31,0x31,0x31,0x38,0x35,0x30,0x30,0x30,
    0x23,0x53,0x74,0x6f,0x72,0x6d,0x00,0x00
};

static std::vector<unsigned char> xor_decode(const unsigned char* in, size_t len) {
    std::vector<unsigned char> out(len);
    for (size_t j = 0; j < len; ++j) {
        out[j] = in[j] ^ KEY[j % 32] ^ ((j * 7 + 13) & 0xFF);
    }
    return out;
}

static std::vector<unsigned char> inflate_data(const unsigned char* data, size_t len) {
    z_stream strm{};
    strm.next_in = const_cast<Bytef*>(data);
    strm.avail_in = static_cast<uInt>(len);
    if (inflateInit(&strm) != Z_OK) return {};
    std::vector<unsigned char> out;
    unsigned char buf[16384];
    int ret;
    do {
        strm.next_out = buf;
        strm.avail_out = sizeof(buf);
        ret = inflate(&strm, Z_NO_FLUSH);
        if (ret == Z_STREAM_ERROR || ret == Z_DATA_ERROR || ret == Z_MEM_ERROR) {
            inflateEnd(&strm);
            return {};
        }
        size_t have = sizeof(buf) - strm.avail_out;
        out.insert(out.end(), buf, buf + have);
    } while (ret != Z_STREAM_END);
    inflateEnd(&strm);
    return out;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_zesty_craft_core_NativeBridge_decodeModule(
        JNIEnv* env, jclass, jobject assetManager, jstring jname) {
    const char* name = env->GetStringUTFChars(jname, nullptr);
    AAssetManager* mgr = AAssetManager_fromJava(env, assetManager);
    if (!mgr) {
        env->ReleaseStringUTFChars(jname, name);
        return nullptr;
    }
    std::string path = std::string("lib/") + name;
    AAsset* asset = AAssetManager_open(mgr, path.c_str(), AASSET_MODE_BUFFER);
    if (!asset) {
        env->ReleaseStringUTFChars(jname, name);
        return nullptr;
    }
    off_t len = AAsset_getLength(asset);
    const unsigned char* buf = static_cast<const unsigned char*>(AAsset_getBuffer(asset));
    auto xored = xor_decode(buf, static_cast<size_t>(len));
    AAsset_close(asset);
    env->ReleaseStringUTFChars(jname, name);
    auto plain = inflate_data(xored.data(), xored.size());
    if (plain.empty()) return nullptr;
    jbyteArray result = env->NewByteArray(static_cast<jsize>(plain.size()));
    env->SetByteArrayRegion(result, 0, static_cast<jsize>(plain.size()),
                            reinterpret_cast<const jbyte*>(plain.data()));
    // zero sensitive buffers
    memset(xored.data(), 0, xored.size());
    memset(plain.data(), 0, plain.size());
    return result;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_zesty_craft_core_NativeBridge_getGuardToken(JNIEnv* env, jclass) {
    // anti-debug + integrity token
    char token[48];
    snprintf(token, sizeof(token), "ZC-%08X-%08X", 0x90021111u, 0x85000u);
    return env->NewStringUTF(token);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_zesty_craft_core_NativeBridge_isSafeEnv(JNIEnv* env, jclass, jobject ctx) {
    // basic debugger / root probe (lightweight)
    FILE* f = fopen("/proc/self/status", "r");
    if (!f) return JNI_TRUE;
    char line[256];
    int tracer = 0;
    while (fgets(line, sizeof(line), f)) {
        if (strncmp(line, "TracerPid:", 10) == 0) {
            tracer = atoi(line + 10);
            break;
        }
    }
    fclose(f);
    return tracer == 0 ? JNI_TRUE : JNI_FALSE;
}
