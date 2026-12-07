package com.tickflow.mockserver

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

private const val DEFAULT_PORT = 8080

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: DEFAULT_PORT
    // 0.0.0.0 so the Android emulator can reach it through 10.0.2.2.
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

/**
 * Server wiring. Kept separate from [main] so tests can boot the exact same module in memory
 * with `testApplication` and no real socket.
 */
fun Application.module() {
    install(ContentNegotiation) { json() }
    install(CallLogging)

    routing {
        get("/health") {
            call.respond(Health(status = "ok"))
        }
    }
}

@Serializable
data class Health(
    val status: String,
)
