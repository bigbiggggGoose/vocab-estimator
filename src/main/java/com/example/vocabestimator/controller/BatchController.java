// BatchController.java
package com.example.vocabestimator.controller;

import com.example.vocabestimator.dto.BatchResultDto;
import com.example.vocabestimator.service.BatchTestService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/v1/batch")
public class BatchController {
    private final BatchTestService batchService;

    // 在 application.properties 里配置导出文件路径
    @Value("${batch.export.path:data/batch_result.csv}")
    private String exportPath;

    public BatchController(BatchTestService batchService) {
        this.batchService = batchService;
    }

    @PostMapping("/export")
    public ResponseEntity<FileSystemResource> exportCsv(@RequestBody BatchRequest request) throws Exception {
        Path csv = Path.of(exportPath);
        batchService.exportStabilityToCsv(
                request.getProportions(),
                request.getLengths(),
                request.getRuns(),
                csv
        );

        FileSystemResource resource = new FileSystemResource(csv.toFile());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(ContentDisposition
                .builder("attachment")
                .filename(csv.getFileName().toString())
                .build());

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }




    @PostMapping("/stability")
    public List<BatchResultDto> computeStability(
         @RequestBody BatchRequest request
    ) {
        return batchService.computeStability(
              request.getProportions(),
                request.getLengths(),
                request.getRuns()
        );
    }
}
