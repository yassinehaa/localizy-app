package org.localyzi.api.service.Interfaces;

import org.localyzi.api.Model.User;

import java.util.List;

public interface PublicService {
    List<User> getServiceProviders();
    User getServiceProvider(Long id);
}
