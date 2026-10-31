plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.changancar.control"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.changancar.control"
        minSdk = 26
        targetSdk = 34
        versionCode = 35
        versionName = "2.2.0-backscreen"
        
        resConfigs("zh", "en")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
        debug {
            isDebuggable = true
        }
    }

    // 绕过旧 APK 文件锁：直接输出到 E 盘
    afterEvaluate {
        tasks.named("packageDebug") {
            doLast {
                copy {
                    from(layout.buildDirectory.dir("outputs/apk/debug"))
                    include("*.apk")
                    into(file("${rootDir}/output"))
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    
    // 网络请求 - OkHttp (轻量)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // JSON解析
    // Android 运行时自带 org.json，用 compileOnly 避免 duplicate class
    
    // 加密库
    implementation("commons-codec:commons-codec:1.16.0")
    
    // 协程
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
}
