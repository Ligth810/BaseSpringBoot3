正常情况下，启动类是放在`com.example.auth`包下的，所以只能扫描`com.example.auth.*`下的包，导致其他模块的类无法被扫描到，
所以需要在`@SpringBootApplication(scanBasePackages = "com.example")`中指定扫描包为`com.example`。
因此，我们将启动类放在`com.example`包下，即可扫描到其他模块的类。（也就是和auth同级）