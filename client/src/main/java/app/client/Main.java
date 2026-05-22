package app.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.*;

import java.net.URI;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        EventLoopGroup group = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());

        try {
            URI uri = new URI("ws://localhost:8080/ws");

            Channel channel = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel channel) {
                            channel.pipeline().addLast(new HttpClientCodec());
                            channel.pipeline().addLast(new HttpObjectAggregator(65536));
                            channel.pipeline().addLast(new WebSocketClientProtocolHandler(
                                    WebSocketClientHandshakerFactory.newHandshaker(
                                            uri, WebSocketVersion.V13,
                                            null, true,
                                            new DefaultHttpHeaders())
                            ));
                            channel.pipeline().addLast(new SimpleChannelInboundHandler<TextWebSocketFrame>() {
                                @Override
                                protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) {
                                    System.out.printf("Server answer: %s%n", msg.text());
                                }

                                @Override
                                public void exceptionCaught(ChannelHandlerContext ctx, Throwable throwable) {
                                    ctx.close();
                                    System.out.printf("[CLIENT] Error caught: %s%n", throwable.getMessage());
                                }
                            });
                        }
                    })
                    .connect(uri.getHost(), uri.getPort())
                    .sync()
                    .channel();

            Scanner scanner = new Scanner(System.in);
            while (true) {
                String text = scanner.nextLine();

                channel.writeAndFlush(new TextWebSocketFrame(text));

                if (text.equalsIgnoreCase("exit")) {
                    channel.close().sync();
                    break;
                }
            }
        } finally {
            group.shutdownGracefully();
        }
    }
}
