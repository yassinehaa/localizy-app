package org.localyzi.api.controller;

import org.localyzi.api.dto.UserDTO;
import org.localyzi.api.service.Impl.UserPersonalDataServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/personal")
@CrossOrigin("*")

public class UserPersonalDataController {
    private final UserPersonalDataServiceImpl service;

    public UserPersonalDataController(UserPersonalDataServiceImpl service) {
        this.service = service;
    }

    @PutMapping("/update")
    public UserDTO update(@RequestParam Long id, @RequestBody UserDTO userDTO) {
        return  service.update(id, userDTO);
    }
}
