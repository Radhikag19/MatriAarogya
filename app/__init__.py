# MatriAarogya app package
# On Windows, TensorFlow's C++ runtime (_pywrap_tensorflow_internal) must be
# loaded before libraries like pandas/pyarrow initialize C++ runtimes or DLL hooks.
try:
    import tensorflow as tf
except Exception:
    pass
