package com.gd.api.orato.domain.user.dto;

import com.gd.api.orato.domain.user.EnglishLevel;
import com.gd.api.orato.domain.user.LearningObjective;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OnboardingDto {
    
    @NotNull(message = "Nível de inglês é obrigatório")
    private EnglishLevel englishLevel;
    
    @NotEmpty(message = "Selecione pelo menos um objetivo")
    private Set<LearningObjective> objectives;
}
