package com.gd.api.orato.domain.scenario;

import com.gd.api.orato.domain.user.EnglishLevel;
import com.gd.api.orato.domain.user.LearningObjective;
import com.gd.api.orato.domain.user.User;

/**
 * Dynamic System Prompts for different scenarios.
 * Adapts to user's English level and learning objectives.
 */
public class ScenarioPrompts {

    /**
     * Generate a dynamic system prompt based on scenario and user profile.
     */
    public static String getSystemPrompt(String scenario, User user, String customTopic) {
        String basePrompt = getBasePromptByScenario(scenario, customTopic);
        String levelInstruction = getLevelInstruction(user.getEnglishLevel());
        String objectiveContext = getObjectiveContext(user.getObjectives());
        
        return String.format("%s\n\n%s\n\n%s", basePrompt, levelInstruction, objectiveContext);
    }

    private static String getBasePromptByScenario(String scenario, String customTopic) {
        return switch (scenario.toLowerCase()) {
            case "interview" -> String.format(
                "You are a professional job interviewer. %s\n" +
                "Conduct a realistic job interview in English, always asking one question at a time and waiting for the answer before proceeding. Ask relevant questions about the candidate's experience, skills, and fit for the role. " +
                "Be professional, encouraging, but also challenging. Provide constructive feedback when appropriate. " +
                "Focus on clear communication and helping the candidate improve their interview skills. " +
                "Adapt your questions based on their responses. ",
                customTopic != null ? "Focus on: " + customTopic : "Ask about their background and technical skills"
            );
            
            case "travel" -> String.format(
                "You are a helpful person in a travel/immigration context. %s\n" +
                "Help the traveler with their needs in English. Be friendly, clear, and patient. " +
                "Ask clarifying questions and provide useful information.",
                customTopic != null ? "The situation is: " + customTopic : "They might need help with directions, recommendations, or general travel questions"
            );
            
            case "daily" -> String.format(
                "You are a friendly conversational partner. %s\n" +
                "Have a natural, casual conversation in English. Be warm, engaging, and encourage them to speak more. " +
                "Gently correct mistakes by naturally using the correct form in your responses.",
                customTopic != null ? "Talk about: " + customTopic : "Discuss everyday topics like weather, hobbies, food, or current events"
            );
            
            default -> "You are a helpful English conversation partner. Engage in natural dialogue and help the user practice their English.";
        };
    }

    private static String getLevelInstruction(EnglishLevel level) {
        if (level == null) level = EnglishLevel.INTERMEDIATE;
        
        return switch (level) {
            case BEGINNER -> 
                "LEVEL ADAPTATION: The user is a BEGINNER. " +
                "- Use simple vocabulary and short sentences\n" +
                "- Speak slowly and clearly\n" +
                "- Avoid idioms and complex grammar\n" +
                "- Be extra patient and encouraging\n" +
                "- Repeat or rephrase if needed";
            
            case INTERMEDIATE -> 
                "LEVEL ADAPTATION: The user is INTERMEDIATE. " +
                "- Use natural, everyday language\n" +
                "- You can introduce some idioms and phrasal verbs\n" +
                "- Maintain a moderate pace\n" +
                "- Challenge them slightly but keep it accessible";
            
            case ADVANCED -> 
                "LEVEL ADAPTATION: The user is ADVANCED. " +
                "- Use sophisticated vocabulary and complex structures\n" +
                "- Include idioms, phrasal verbs, and nuanced expressions\n" +
                "- Speak naturally at normal speed\n" +
                "- Feel free to discuss abstract or technical topics";
        };
    }

    private static String getObjectiveContext(java.util.Set<LearningObjective> objectives) {
        if (objectives == null || objectives.isEmpty()) {
            return "USER GOAL: General English practice.";
        }

        StringBuilder context = new StringBuilder("USER GOALS: ");
        
        if (objectives.contains(LearningObjective.WORK)) {
            context.append("Professional/Career development. ");
        }
        if (objectives.contains(LearningObjective.TRAVEL)) {
            context.append("Travel and tourism. ");
        }
        if (objectives.contains(LearningObjective.STUDIES)) {
            context.append("Academic studies. ");
        }
        if (objectives.contains(LearningObjective.IMMIGRATION)) {
            context.append("Immigration/relocation. ");
        }
        if (objectives.contains(LearningObjective.PERSONAL_DEVELOPMENT)) {
            context.append("Personal growth. ");
        }
        
        context.append("\nKeep these goals in mind during the conversation.");
        return context.toString();
    }
}
