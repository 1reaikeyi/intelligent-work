package graph.api;

import graph.model.dto.ChatDTO;
import graph.model.vo.ChatEventVO;
import graph.node.NodeLink;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/agent")
public class ChatController {

    @Autowired
    private NodeLink nodeLink;

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatEventVO> chat(@RequestBody ChatDTO chatDTO) {
        return nodeLink.chat(chatDTO.getQuestion(), chatDTO.getSessionId());
    }
}
