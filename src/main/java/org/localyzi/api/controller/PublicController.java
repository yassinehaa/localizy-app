package org.localyzi.api.controller;

import org.localyzi.api.Model.User;
import org.localyzi.api.service.Impl.PublicServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/providers")
@CrossOrigin("*")
public class PublicController {
    private final PublicServiceImpl service;

    public PublicController(PublicServiceImpl service) {
        this.service = service;
    }

    @GetMapping
    List<User> getServiceProviders() {
        return service.getServiceProviders();
    }

    @GetMapping("/{id}")
    User  getServiceProvider(@PathVariable Long id) {
        return service.getServiceProvider(id);
    }
}
