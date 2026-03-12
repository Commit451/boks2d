package io.github.joaomcl.boks2d.cmpapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform