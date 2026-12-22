# Optional runtime and model delivery

The host dynamic feature owns `ai-runtime-litertlm` and its vendor dependency. The base can use `ai-core` contracts and existing deterministic logic without packaging native libraries or model weights. Applications manage models in their private storage, verify exact size and SHA-256, and load only after entitlement and device checks.

## Verified Android candidates

On-demand delivery of the runtime in a dynamic feature module has been exercised with a real model on 4 KB and 16 KB Android x86_64 emulators.

The LiteRT-LM runtime supports `arm64-v8a` and `x86_64`. Bundletool rejects an on-demand feature containing it when the base module covers more ABIs, so a host that ships the runtime this way targets 64-bit devices in that build. Verify signed Play delivery and upgrades before releasing.

## Inference contract

`LocalInferenceEngine` exposes started, streaming text and completed events, with cancellation and unload. The adapter bridges the vendor callback API. This preserves support for applications that resolve coroutines versions without the newer Flow helper API. The `0.1.7` publication uses LiteRT-LM 0.21.0 and Kotlin 2.5.0. The `0.1.1` publication used LiteRT-LM 0.18.1 and Kotlin 2.3.21. The previous `0.1.0` publication used LiteRT-LM 0.16.1. Narrow structured selection can use `InferenceRequest.allowedOutputTokens`. The engine enables response format and constrains generation to the supplied ASCII IDs. The host still validates the completed ID and renders the corresponding known fact. Keep external content out of tool definitions and system instructions.

The verified Granite model is the Apache 2.0 LiteRT community conversion of IBM Granite 4.0 350M, file `granite-4.0-350m_q8_ekv1280.litertlm`, size 468,209,584 bytes, SHA-256 `c8e9a29493f62b7c44461fb36980987c4c1454c75e95f57ba0539a8edc9dce76`. [Model source and license](https://huggingface.co/litert-community/granite-4.0-350m-litert-lm) · [Callback compatibility issue](https://github.com/google-ai-edge/LiteRT-LM/issues/3334)
