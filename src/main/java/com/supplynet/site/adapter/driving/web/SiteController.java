package com.supplynet.site.adapter.driving.web;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.site.application.port.driving.ManageSitesUseCase;
import com.supplynet.site.domain.SiteType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites")
@RequiredArgsConstructor
class SiteController {

    private final ManageSitesUseCase sites;

    @GetMapping
    PageResult<SiteResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) SiteType type,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return sites.list(q, type, active, new PageQuery(page, size)).map(SiteResponse::of);
    }

    @GetMapping("/{id}")
    SiteResponse get(@PathVariable long id) {
        return SiteResponse.of(sites.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SiteResponse create(@Valid @RequestBody SiteRequest request) {
        return SiteResponse.of(sites.create(request.toCommand()));
    }

    @PutMapping("/{id}")
    SiteResponse update(@PathVariable long id, @Valid @RequestBody SiteRequest request) {
        return SiteResponse.of(sites.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        sites.delete(id);
    }
}
