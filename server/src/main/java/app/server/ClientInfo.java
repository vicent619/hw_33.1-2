package app.server;

import io.netty.channel.Channel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ClientInfo {
    private String name;
    private LocalDateTime connectionTime;
    private Channel channel;
}
