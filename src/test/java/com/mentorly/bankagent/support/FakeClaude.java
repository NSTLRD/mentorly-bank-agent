package com.mentorly.bankagent.support;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

import com.sun.net.httpserver.HttpServer;

/** A local stand-in for the Claude API: it answers with scripted replies and records every request. */
public class FakeClaude {

    public final List<String> requests = new CopyOnWriteArrayList<>();
    private final Queue<String> replies = new ConcurrentLinkedQueue<>();
    private final HttpServer server;

    public FakeClaude() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        }
        catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
        server.createContext("/", exchange -> {
            requests.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            String reply = replies.poll();
            byte[] body = (reply != null ? reply : "{}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(reply != null ? 200 : 400, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    public String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    public void reset() {
        requests.clear();
        replies.clear();
    }

    public FakeClaude says(String text) {
        return reply("end_turn", "{\"type\":\"text\",\"text\":\"%s\",\"citations\":null}".formatted(text));
    }

    public FakeClaude calls(String tool, String input) {
        return reply("tool_use", "{\"type\":\"tool_use\",\"id\":\"toolu_%d\",\"name\":\"%s\",\"input\":%s,\"caller\":{\"type\":\"direct\"}}"
                .formatted(System.nanoTime(), tool, input));
    }

    private FakeClaude reply(String stopReason, String block) {
        replies.add("""
                {"id":"msg_1","type":"message","role":"assistant","model":"claude-opus-5-6","content":[%s],
                 "stop_reason":"%s","stop_sequence":null,"usage":{"input_tokens":1,"output_tokens":1}}
                """.formatted(block, stopReason));
        return this;
    }
}
