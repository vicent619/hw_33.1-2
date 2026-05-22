package app.server;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class HWServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {
    private static final Map<Channel, ClientInfo> ACTIVE_CLIENTS = new ConcurrentHashMap<>();
    private static final AtomicInteger CLIENT_COUNTER = new AtomicInteger(1);

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();

        String clientName = "client-%d".formatted(CLIENT_COUNTER.getAndIncrement());

        ClientInfo client = new ClientInfo(clientName, LocalDateTime.now(), channel);
        ACTIVE_CLIENTS.put(channel, client);

        System.out.printf("[SERVER] '%s' connected%n", clientName);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();

        ClientInfo client = ACTIVE_CLIENTS.remove(channel);
        if (client != null) System.out.printf("[SERVER] '%s' disconnected%n", client.getName());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) {
        Channel channel = ctx.channel();
        String message = frame.text();

        ClientInfo client = ACTIVE_CLIENTS.get(channel);

        if (message.equalsIgnoreCase("exit")) {
            ACTIVE_CLIENTS.remove(channel);
            channel.close();
            System.out.printf("[SERVER] '%s' disconnected%n", client.getName());
            return;
        }

        System.out.printf("[%s] %s%n", client.getName(), message);

        channel.writeAndFlush(new TextWebSocketFrame("Your name: '%s'; Your message: '%s'"
                .formatted(client.getName(), message)));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable throwable) {
        ctx.close();
        System.out.printf("[SERVER] Error caught: %s%n", throwable.getMessage());
    }
}
