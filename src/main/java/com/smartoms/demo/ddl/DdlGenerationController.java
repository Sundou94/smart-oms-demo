package com.smartoms.demo.ddl;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ddl")
public class DdlGenerationController {

    private final SchemaDdlService schemaDdlService;

    public DdlGenerationController(SchemaDdlService schemaDdlService) {
        this.schemaDdlService = schemaDdlService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<DdlSnapshotResponse>> generate(@RequestBody DdlGenerationRequest request) {
        return ResponseEntity.ok(schemaDdlService.generateAndStore(request));
    }
}
