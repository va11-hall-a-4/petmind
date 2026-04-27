package com.petmind.service;

import com.petmind.entity.Pet;
import com.petmind.entity.User;
import com.petmind.mapper.PetMapper;
import com.petmind.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PetService {

    private final PetMapper petMapper;
    private final UserMapper userMapper;
    private final OssService ossService;

    public PetService(PetMapper petMapper, UserMapper userMapper, OssService ossService) {
        this.petMapper = petMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
    }

    public List<Pet> getUserPets() {
        User user = getCurrentUserEntity();
        List<Pet> pets = petMapper.selectList(new LambdaQueryWrapper<Pet>()
                .eq(Pet::getUserId, user.getId())
                .orderByDesc(Pet::getIsDefault)
                .orderByDesc(Pet::getCreateTime));
        pets.forEach(this::decoratePet);
        return pets;
    }

    public Pet savePet(Pet pet) {
        User user = getCurrentUserEntity();

        pet.setUserId(user.getId());
        pet.setPhoto(ossService.normalizeStoredUrl(pet.getPhoto()));
        Long petCount = petMapper.selectCount(new LambdaQueryWrapper<Pet>().eq(Pet::getUserId, user.getId()));

        if (petCount == 0) {
            pet.setIsDefault(true);
        } else if (Boolean.TRUE.equals(pet.getIsDefault())) {
            clearDefaultPet(user.getId());
        }

        petMapper.insert(pet);
        return decoratePet(petMapper.selectById(pet.getId()));
    }

    public Pet updatePet(Long petId, Pet pet) {
        User user = getCurrentUserEntity();
        Pet existingPet = getOwnedPet(petId, user.getId());

        existingPet.setName(pet.getName());
        existingPet.setSpecies(pet.getSpecies());
        existingPet.setBreed(pet.getBreed());
        existingPet.setAgeMonths(pet.getAgeMonths());
        existingPet.setGender(pet.getGender());
        existingPet.setPhoto(ossService.normalizeStoredUrl(pet.getPhoto()));

        if (pet.getIsDefault() != null) {
            if (Boolean.TRUE.equals(pet.getIsDefault())) {
                clearDefaultPet(user.getId());
                existingPet.setIsDefault(true);
            } else if (Boolean.TRUE.equals(existingPet.getIsDefault())) {
                Pet replacement = petMapper.selectOne(new LambdaQueryWrapper<Pet>()
                        .eq(Pet::getUserId, user.getId())
                        .ne(Pet::getId, petId)
                        .last("LIMIT 1"));
                if (replacement != null) {
                    replacement.setIsDefault(true);
                    petMapper.updateById(replacement);
                    existingPet.setIsDefault(false);
                }
            } else {
                existingPet.setIsDefault(false);
            }
        }

        petMapper.updateById(existingPet);
        return decoratePet(petMapper.selectById(existingPet.getId()));
    }

    public void deletePet(Long petId) {
        User user = getCurrentUserEntity();
        Pet pet = getOwnedPet(petId, user.getId());
        boolean wasDefault = Boolean.TRUE.equals(pet.getIsDefault());

        petMapper.deleteById(petId);

        if (wasDefault) {
            Pet replacement = petMapper.selectOne(new LambdaQueryWrapper<Pet>()
                    .eq(Pet::getUserId, user.getId())
                    .orderByDesc(Pet::getCreateTime)
                    .last("LIMIT 1"));
            if (replacement != null) {
                replacement.setIsDefault(true);
                petMapper.updateById(replacement);
            }
        }
    }

    private void clearDefaultPet(Long userId) {
        petMapper.update(
                null,
                new LambdaUpdateWrapper<Pet>()
                        .eq(Pet::getUserId, userId)
                        .set(Pet::getIsDefault, false)
        );
    }

    private Pet getOwnedPet(Long petId, Long userId) {
        Pet pet = petMapper.selectById(petId);
        if (pet == null || !userId.equals(pet.getUserId())) {
            throw new RuntimeException("宠物不存在或无权操作");
        }
        return pet;
    }

    private Pet decoratePet(Pet pet) {
        if (pet == null) {
            return null;
        }
        pet.setPhoto(ossService.resolveAccessibleUrl(pet.getPhoto()));
        return pet;
    }

    private User getCurrentUserEntity() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            throw new RuntimeException("用户未登录或不存在");
        }

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, username).or().eq(User::getEmail, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户未登录或不存在");
        }

        return user;
    }
}
