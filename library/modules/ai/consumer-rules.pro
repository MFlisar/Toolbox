# TEST
# https://github.com/googlesamples/mlkit/issues/1071#issuecomment-7250918864
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    public <init>();
    public java.util.List getComponents();
}
