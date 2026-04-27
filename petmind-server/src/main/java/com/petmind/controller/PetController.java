package com.petmind.controller;

import com.petmind.common.Result;
import com.petmind.entity.Pet;
import com.petmind.service.PetService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @GetMapping
    public Result<List<Pet>> getUserPets() {
        try {
            return Result.success(petService.getUserPets());
        } catch (Exception e) {
            return Result.error("加载宠物列表失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<Pet> savePet(@RequestBody Pet pet) {
        try {
            Pet savedPet = petService.savePet(pet);
            return Result.success(savedPet);
        } catch (Exception e) {
            return Result.error("保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Pet> updatePet(@PathVariable Long id, @RequestBody Pet pet) {
        try {
            Pet updatedPet = petService.updatePet(id, pet);
            return Result.success(updatedPet);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePet(@PathVariable Long id) {
        try {
            petService.deletePet(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
