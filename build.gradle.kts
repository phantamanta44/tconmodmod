plugins {
    id("st.evening.mc.prelude.build") version "1.0.3"
    id("maven-publish")
}

group = "xyz.phanta.tconmodmod"
version = "1.0.5"

preludeBuild {
    modId = "tconmodmod"
    mod {
        constantsClass = "TMMConsts"
    }
    minecraft {
        mcVersion = "1.12.2"
        deobf {
            mappingsChannel = "stable"
            mappingsVersion = "39"
        }
    }
}

repositories {
    mavenLocal()
    maven {
        name = "CurseMaven"
        url = uri("https://www.cursemaven.com/")
        content {
            includeGroup("curse.maven")
        }
    }
    maven {
        name = "DVS1 Repo"
        url = uri("https://dvs1.progwml6.com/files/maven")
    }
}

dependencies {
    implementation(rfg.deobf("slimeknights.mantle:Mantle:1.12-1.3.3.56"))
    implementation(rfg.deobf("slimeknights:TConstruct:1.12.2-2.13.0.184"))
    implementation(rfg.deobf("curse.maven:constructs-armory-287683:2882794")) // 1.2.5.4
}
