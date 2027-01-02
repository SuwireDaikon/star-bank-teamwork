package com.credit.recommendations.main.telegram.bot;


import com.credit.recommendations.main.service.RecommendationService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdateListener implements UpdatesListener {

    private final TelegramBot telegramBot;
    private final RecommendationService recommendationService;

    public TelegramBotUpdateListener(TelegramBot telegramBot, RecommendationService recommendationService) {
        this.telegramBot = telegramBot;
        this.recommendationService = recommendationService;
    }

    //Ссылка на тест RegEx - https://regex101.com/?regex=%5E%5C%2Frecommend%5Cs%7B1%2C3%7D%28%5B%5E%5Cs%5D%7B1%2C255%7D%29&testString=%2Frecommend+++useeernameee++++&flags=gm&flavor=pcre2&delimiter=%2F
    //Структура для recommendPatternForUsername.
    //Начинается с /recommend потом от 1 до 3 пробельных символов, от 1 до 255 (макс размер username в БД) не пробельных - группа 1
    static final Pattern recommendPatternForUsername = Pattern.compile("^/recommend\\s{1,3}(\\S{1,255})");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {

            if (update.message() != null && update.message().text() != null) {
                processTextMessages(update);
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }


    public void processTextMessages(Update update) {

        String text = update.message().text();
        long chatId = update.message().chat().id();

        if ("/start".equals(text)) {
            SendMessage request = new SendMessage(chatId, "Бот работает\nДоступные команды:\n/recommend username");
            telegramBot.execute(request);
            return;
        }
        Matcher m = recommendPatternForUsername.matcher(text);
        if (m.matches()) {
            String username = m.group(1);
            telegramBot.execute(new SendMessage(chatId, recommendationService.getTextHtmlRecommendationsByUsername(username)).parseMode(ParseMode.HTML));
        }


    }
}
