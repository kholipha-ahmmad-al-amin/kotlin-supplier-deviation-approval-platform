package com.equisaas.deviation

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

private val workflow = DeviationWorkflow()
fun main() { val server = HttpServer.create(InetSocketAddress("0.0.0.0", 16500), 0); server.createContext("/health") { response(it, 200, "{\"status\":\"ok\"}") }; server.createContext("/deviations") { exchange -> try { val query = query(exchange.requestURI.rawQuery); val role = exchange.requestHeaders.getFirst("X-Role") ?: ""; val deviation = when (query["action"]) { null -> workflow.submit(role, query["id"] ?: "", query["supplierId"] ?: "", query["description"] ?: "", query["severity"] ?: ""); "assess" -> workflow.assess(role, query["id"] ?: "", query["mitigation"] ?: ""); "approve" -> workflow.approve(role, query["id"] ?: ""); else -> throw DeviationException("VALIDATION", "unsupported action") }; response(exchange, 200, "{\"id\":\"${deviation.id}\",\"state\":\"${deviation.state}\"}") } catch (error: DeviationException) { response(exchange, when (error.code) { "FORBIDDEN" -> 403; "NOT_FOUND" -> 404; "CONFLICT" -> 409; else -> 400 }, "{\"code\":\"${error.code}\"}") } }; server.start() }
private fun query(raw: String?): Map<String, String> = raw?.split("&")?.associate { val parts = it.split("=", limit = 2); URLDecoder.decode(parts[0], StandardCharsets.UTF_8) to if (parts.size > 1) URLDecoder.decode(parts[1], StandardCharsets.UTF_8) else "" } ?: emptyMap()
private fun response(exchange: com.sun.net.httpserver.HttpExchange, status: Int, body: String) { val bytes = body.toByteArray(); exchange.responseHeaders.add("content-type", "application/json"); exchange.sendResponseHeaders(status, bytes.size.toLong()); exchange.responseBody.use { it.write(bytes) } }
