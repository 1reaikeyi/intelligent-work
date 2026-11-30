package visual.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import visual.service.VisualService;

@RestController
public class VisualController {
    @Autowired
    private VisualService visualService;
    @PostMapping
    public Flux<String> chat(@RequestParam MultipartFile file){
        return visualService.visual(file);
    }
}
