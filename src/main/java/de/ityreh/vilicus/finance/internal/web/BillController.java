package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.BillDetectionService;
import de.ityreh.vilicus.finance.internal.service.BillService;
import de.ityreh.vilicus.finance.internal.web.dto.BillCandidateDto;
import de.ityreh.vilicus.finance.internal.web.dto.BillDto;
import de.ityreh.vilicus.finance.internal.web.dto.CreateBillRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/finance/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;
    private final BillDetectionService detectionService;

    @GetMapping
    public List<BillDto> list() {
        return billService.list();
    }

    @GetMapping("/candidates")
    public List<BillCandidateDto> candidates() {
        return detectionService.candidates();
    }

    @PostMapping
    public ResponseEntity<BillDto> track(@Valid @RequestBody CreateBillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billService.track(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        billService.archive(id);
        return ResponseEntity.noContent().build();
    }
}
