package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferDtos.CreateTutoringOfferRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferDtos.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class TutoringOfferController {

    private final TutoringOfferService tutoringOfferService;

    public TutoringOfferController(TutoringOfferService tutoringOfferService) {
        this.tutoringOfferService = tutoringOfferService;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody CreateTutoringOfferRequest request) {
        TutoringOfferResponse created = tutoringOfferService.create(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse get(@PathVariable Long id) {
        return tutoringOfferService.get(id);
    }

    /** Lists offers, optionally filtered by topic tag: {@code GET /api/offers?tag=collections}. */
    @GetMapping
    public List<TutoringOfferResponse> list(@RequestParam(required = false) String tag) {
        return tutoringOfferService.list(tag);
    }
}
