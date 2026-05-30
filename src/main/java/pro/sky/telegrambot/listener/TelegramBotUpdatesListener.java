package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;




@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository repository;

    private static final Pattern PATTERN = Pattern.compile(
            "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)"
    );

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update: updates) {
            if (update.message() != null && update.message().text() != null) {

                String text = update.message().text();
                Long chatId = update.message().chat().id();

                if ("/start".equals(text)) {
                    SendMessage message = new SendMessage(chatId,
                            "Привет! Я твой бот для напоминаний \n" +
                                    "Отправь мне сообщение в формате:\n" +
                                    "дд.мм.гггг чч:мм Текст напоминания\n"+
                                    "Например: 03.06.2026 23:59 Сдать курсовую работу");
                    telegramBot.execute(message);
                    continue;
                }
                Matcher matcher = PATTERN.matcher(text);
                if (matcher.matches()) {
                    String dateStr = matcher.group(1);
                    String taskText = matcher.group(3);

                    try {

                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                        LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);

                        NotificationTask task = new NotificationTask();
                        task.setChatId(chatId);
                        task.setMessage(taskText);
                        task.setDateTime(dateTime);
                        repository.save(task);

                        SendMessage message = new SendMessage(chatId,
                                "Сохранила напоминание на " + dateStr);
                        telegramBot.execute(message);

                    } catch (Exception e) {
                        SendMessage message = new SendMessage(chatId,
                                "Ошибка в дате! Используй формат дд.мм.гггг");
                        telegramBot.execute(message);
                    }
                    continue;
                }`

                SendMessage message = new SendMessage(chatId,
                        "Я тебя не понимаю. Используй формат:\n" +
                                "дд.мм.гггг чч:мм Текст напоминания");
                telegramBot.execute(message);
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
