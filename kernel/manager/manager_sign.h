#ifndef MANAGER_SIGN_H
#define MANAGER_SIGN_H

// EasySU (kaer) - the only manager recognized by this kernel
#define EXPECTED_SIZE_EASYSU 0x327
#define EXPECTED_HASH_EASYSU "78fd2f512c943def75479da132102877ced0ab2806aec04cd078211f2974a193"

typedef struct {
    unsigned size;
    const char *sha256;
} apk_sign_key_t;

#endif /* MANAGER_SIGN_H */
