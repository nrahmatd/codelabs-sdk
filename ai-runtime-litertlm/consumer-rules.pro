# JNI callbacks and Gson use LiteRT-LM member names at runtime.
-keep class com.google.ai.edge.litertlm.** { *; }
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, Signature
-keep class * implements com.google.ai.edge.litertlm.ToolSet { *; }
