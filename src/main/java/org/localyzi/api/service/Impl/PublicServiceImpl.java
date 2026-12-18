package org.localyzi.api.service.Impl;

import org.localyzi.api.Model.User;
import org.localyzi.api.Repositories.UserRepository;
import org.localyzi.api.service.Interfaces.PublicService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicServiceImpl implements PublicService {
    private final UserRepository repository;

    public PublicServiceImpl(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<User> getServiceProviders() {
        return repository.getAllServiceProviders();
    }

    @Override
    public  User getServiceProvider(Long id) {
        return repository.findUserById(id);
    }
}
