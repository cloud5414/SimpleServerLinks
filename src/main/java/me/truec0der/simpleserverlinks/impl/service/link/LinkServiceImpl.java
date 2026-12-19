package me.truec0der.simpleserverlinks.impl.service.link;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import me.truec0der.simpleserverlinks.config.configs.MainConfig;
import me.truec0der.simpleserverlinks.interfaces.service.link.LinkService;
import me.truec0der.simpleserverlinks.util.MessageUtil;
import org.bukkit.ServerLinks;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LinkServiceImpl implements LinkService {
    MainConfig mainConfig;

    @Override
    public void handleLinks(String playerName, ServerLinks serverLinks) {
        if (!mainConfig.isAllowThirdParty()) {
            for (ServerLinks.ServerLink link : List.copyOf(serverLinks.getLinks())) {
                serverLinks.removeLink(link);
            }
        }
        if (mainConfig.isSendTypeLinksFirst() && mainConfig.isStatusLinksType())
            sendTypeLinks(mainConfig.getLinksType(), serverLinks);
        if (playerName != null && mainConfig.isStatusLinksNickname() && hasPlayerLinks(playerName)) {
            sendPlayerLinks(getPlayerLinks(playerName), serverLinks);
            sendTypeLinksIfNeeded(serverLinks);
            return;
        }
        if (mainConfig.isStatusLinksDefault()) {
            sendDefaultLinks(mainConfig.getLinksDefault(), serverLinks);
            sendTypeLinksIfNeeded(serverLinks);
        }
    }

    public Map<?, ?> getPlayerLinks(String playerName) {
        return mainConfig.getLinksNickname().stream().filter(nicknameLink -> nicknameLink.containsKey(playerName)).findFirst().orElse(null);
    }

    public boolean hasPlayerLinks(String playerName) {
        return getPlayerLinks(playerName) != null;
    }

    public void sendDefaultLinks(List<Map<?, ?>> list, ServerLinks serverLinks) {
        list.forEach(link -> {
            String name = (String) link.get("name");
            String url = (String) link.get("url");
            try {
                serverLinks.addLink(MessageUtil.serialize(name), new URI(url));
            } catch (URISyntaxException ignored) {
            }
        });
    }

    public void sendTypeLinks(List<Map<?, ?>> list, ServerLinks serverLinks) {
        list.forEach(link -> {
            String type = (String) link.get("type");
            String url = (String) link.get("url");
            try {
                serverLinks.addLink(ServerLinks.Type.valueOf(type), new URI(url));
            } catch (URISyntaxException ignored) {
            }
        });
    }

    public void sendPlayerLinks(Map<?, ?> map, ServerLinks serverLinks) {
        map.forEach((key, value) -> {
            List<?> linkList = (List<?>) value;
            linkList.forEach(link -> {
                Map<?, ?> linkMap = (Map<?, ?>) link;
                String name = (String) linkMap.get("name");
                String url = (String) linkMap.get("url");
                try {
                    serverLinks.addLink(MessageUtil.serialize(name), new URI(url));
                } catch (URISyntaxException ignored) {
                }
            });
        });
    }

    private void sendTypeLinksIfNeeded(ServerLinks serverLinks) {
        if (!mainConfig.isSendTypeLinksFirst() && mainConfig.isStatusLinksType()) {
            sendTypeLinks(mainConfig.getLinksType(), serverLinks);
        }
    }
}
