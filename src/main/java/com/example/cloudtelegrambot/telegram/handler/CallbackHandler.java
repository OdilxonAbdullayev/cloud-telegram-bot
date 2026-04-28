package com.example.cloudtelegrambot.telegram.handler;

import com.example.cloudtelegrambot.entity.channel.ChannelEntity;
import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.entity.storage.StorageEntity;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.entity.user.UserAction;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.service.channel.ChannelService;
import com.example.cloudtelegrambot.service.note.NoteService;
import com.example.cloudtelegrambot.service.storage.StorageService;
import com.example.cloudtelegrambot.service.user.UserService;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import com.example.cloudtelegrambot.telegram.service.KeyboardService;
import com.example.cloudtelegrambot.telegram.service.MessageService;
import com.example.cloudtelegrambot.telegram.service.TextService;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.security.Key;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.example.cloudtelegrambot.core.Constants.BotCommand.*;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class CallbackHandler {
    private static final Logger _logger = LoggerFactory.getLogger(CallbackHandler.class);
    @Setter
    private UserEntity user;
    @Setter
    private TextService textService;
    @Setter
    private CallbackQuery callbackQuery;
    private final MessageService messageService;
    private final TelegramBot telegramBot;
    private final UserService userService;
    private final ChannelService channelService;
    private final NoteService noteService;
    private final StorageService storageService;

    public void handler() {
        switch (getData()) {
            case CALL_CHANNEL_RESULT, CALL_MAIN_MENU -> {
                deleteMessage();
                user.setUserAction(UserAction.START);
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.startMessage(), KeyboardService.getMainKeyboard(user, textService, telegramBot));
                return;
            }

            case IMAGE_BUTTON -> {
                deleteMessage();
                user.setUserAction(UserAction.SEND_SAVED_THINGS);
                user.setStep("image");
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getSendSavedThings("\uD83D\uDDBC Rasm"), KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }

            case VIDEO_BUTTON -> {
                deleteMessage();
                user.setUserAction(UserAction.SEND_SAVED_THINGS);
                user.setStep("video");
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getSendSavedThings("\uD83C\uDFAC Video"), KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }

            case FILE_BUTTON -> {
                deleteMessage();
                user.setUserAction(UserAction.SEND_SAVED_THINGS);
                user.setStep("file");
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getSendSavedThings("\uD83D\uDCC4 Fayl"), KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }

            case AUDIO_BUTTON -> {
                deleteMessage();
                user.setUserAction(UserAction.SEND_SAVED_THINGS);
                user.setStep("audio");
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getSendSavedThings("\uD83C\uDFB5 Audio"), KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }

            case PASSWORD_BUTTON -> {
                deleteMessage();
                user.setUserAction(UserAction.SEND_SAVED_THINGS);
                user.setStep("password");
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getSendSavedThings("\uD83D\uDD17 Parol"), KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }
        }

        if (getData().contains(DOWNLOAD_BY_TYPE_BUTTON) && user.getUserAction() == UserAction.DOWNLOAD_MENU) {
            String typeStr = getData().split("=")[1];
            StorageType type = StorageType.valueOf(typeStr);

            List<LocalDate> allDates = storageService.getDatesByUserAndType(user.getId(), type);

            if (allDates.isEmpty()) {
                messageService.sendMessage(getChatId(), "❌ Hech narsa topilmadi");
                return;
            }

            int page = 0;
            int size = 5;

            List<LocalDate> pageDates = messageService.paginate(allDates, page, size);

            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            for (LocalDate date : pageDates) {
                InlineKeyboardButton btn = new InlineKeyboardButton();
                btn.setText("📅 " + date);
                btn.setCallbackData(DOWNLOAD_BY_DATE + type + "_" + date);

                rows.add(List.of(btn));
            }

            // ➡️ NEXT PAGE
            if ((page + 1) * size < allDates.size()) {
                InlineKeyboardButton next = new InlineKeyboardButton();
                next.setText("➡️ Keyingi");
                next.setCallbackData(DATE_PAGE + type + "_" + (page + 1));

                rows.add(List.of(next));
            }

            InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
            kb.setKeyboard(rows);

            messageService.sendMessage(
                    getChatId(),
                    "\uD83D\uDCC6 Qaysi sanani tanlaysiz?",
                    kb
            );

            return;
        }

        if (getData().startsWith(DATE_PAGE) && user.getUserAction() == UserAction.DOWNLOAD_MENU) {
            deleteMessage();
            String[] parts = getData().split("=")[1].split("_");

            StorageType type = StorageType.valueOf(parts[0]);
            int page = Integer.parseInt(parts[1]);

            List<LocalDate> allDates = storageService.getDatesByUserAndType(user.getId(), type);

            List<LocalDate> pageDates = messageService.paginate(allDates, page, 5);

            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            for (LocalDate date : pageDates) {
                InlineKeyboardButton btn = new InlineKeyboardButton();
                btn.setText("📅 " + date);
                btn.setCallbackData(DOWNLOAD_BY_DATE + type + "_" + date);

                rows.add(List.of(btn));
            }

            // prev
            if (page > 0) {
                InlineKeyboardButton prev = new InlineKeyboardButton();
                prev.setText("⬅️ Oldingi");
                prev.setCallbackData(DATE_PAGE + type + "_" + (page - 1));

                rows.add(List.of(prev));
            }

            // next
            if ((page + 1) * 5 < allDates.size()) {
                InlineKeyboardButton next = new InlineKeyboardButton();
                next.setText("➡️ Keyingi");
                next.setCallbackData(DATE_PAGE + type + "_" + (page + 1));

                rows.add(List.of(next));
            }

            messageService.sendMessage(
                    getChatId(),
                    "📅 Qaysi sanani tanlaysiz?",
                    new InlineKeyboardMarkup(rows)
            );

            return;
        }

        if (getData().startsWith(DOWNLOAD_BY_DATE) && user.getUserAction() == UserAction.DOWNLOAD_MENU) {
            deleteMessage();

            try {
                // 🔥 DATA PARSE
                String data = getData().split("=")[1];
                String[] parts = data.split("_");

                StorageType type = StorageType.valueOf(parts[0]);
                LocalDate date = LocalDate.parse(parts[1]);

                // 🔥 DB DAN OLISH
                List<StorageEntity> list =
                        storageService.findByUserIdAndTypeAndDate(user.getId(), type, date);

                if (list.isEmpty()) {
                    messageService.sendMessage(getChatId(), "❌ Hech narsa topilmadi");
                    return;
                }

                messageService.sendMessage(
                        getChatId(),
                        "📦 " + date + " sanasidagi fayllar (" + list.size() + " ta):"
                );

                // 🔥 HAR BIR FILE NI YUBORISH
                for (StorageEntity storage : list) {

                    messageService.copyMessageWithKeyboard(
                            getChatId(),
                            telegramBot.getChannelId(),
                            storage.getMessageId(),
                            KeyboardService.getDownloadActions(storage.getId())
                    );
                }

            } catch (Exception e) {
                _logger.error("DOWNLOAD_BY_DATE ERROR: " + e.getMessage());
                messageService.sendMessage(getChatId(), "❌ Xatolik yuz berdi");
            }

            return;
        }

        if (getData().contains(FAVORITE_TYPE_BUTTON) && user.getUserAction() == UserAction.FAVORITES_MENU) {
            String typeStr = getData().split("=")[1];
            StorageType type = StorageType.valueOf(typeStr);

            int page = 0;      // 🔥 start sahifa
            int size = 5;      // 🔥 har sahifada 5 ta

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            Page<StorageEntity> result = storageService
                    .findByUserIdAndIsFavoriteTrueAndType(user.getId(), type, pageable);
            List<StorageEntity> list = result.getContent();

            if (list.isEmpty()) {
                messageService.sendMessage(getChatId(), "❌ Hech narsa topilmadi");
                return;
            }

            messageService.sendMessage(
                    getChatId(),
                    "⭐ Sevimlilar",
                    KeyboardService.getFavoritesByType(type, list, result, page)
            );

            return;
        }

        if (getData().contains(FAVORITE_PAGE) && user.getUserAction() == UserAction.FAVORITES_MENU) {
            deleteMessage();
            String[] data = getData().split("=")[1].split("_");

            StorageType type = StorageType.valueOf(data[0]);
            int page = Integer.parseInt(data[1]);

            int size = 5;

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            Page<StorageEntity> result = storageService
                    .findByUserIdAndIsFavoriteTrueAndType(user.getId(), type, pageable);

            List<StorageEntity> list = result.getContent();

            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            for (StorageEntity s : list) {
                InlineKeyboardButton btn = new InlineKeyboardButton();
                btn.setText(KeyboardService.buildLabel(s));
                btn.setCallbackData(FAVORITE_VIEW + s.getId());

                rows.add(List.of(btn));
            }

            List<InlineKeyboardButton> nav = new ArrayList<>();

            // ⬅️ prev
            if (page > 0) {
                InlineKeyboardButton prev = new InlineKeyboardButton();
                prev.setText("⬅️");
                prev.setCallbackData(FAVORITE_PAGE + type + "_" + (page - 1));
                nav.add(prev);
            }

            // ➡️ next
            if (result.hasNext()) {
                InlineKeyboardButton next = new InlineKeyboardButton();
                next.setText("➡️");
                next.setCallbackData(FAVORITE_PAGE + type + "_" + (page + 1));
                nav.add(next);
            }

            if (!nav.isEmpty()) {
                rows.add(nav);
            }

            InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
            kb.setKeyboard(rows);

            messageService.sendMessage(
                    getChatId(),
                    "⭐ Sevimlilar",
                    kb
            );

            return;
        }

        if (getData().contains(FAVORITE_VIEW) && user.getUserAction() == UserAction.FAVORITES_MENU) {
            Long storageId = Long.valueOf(getData().split("=")[1]);
            StorageEntity storage = storageService.getOne(storageId).orElse(null);
            deleteMessage();

            // ❌ null yoki boshqa user bo‘lsa block
            if (storage == null || !storage.getUserId().equals(user.getId())) {
                messageService.sendMessage(getChatId(), "❌ Topilmadi");
                return;
            }

            // 📤 kanal -> user
            messageService.copyMessageWithKeyboard(
                    getChatId(),
                    telegramBot.getChannelId(),
                    storage.getMessageId(),
                    KeyboardService.getFavoriteMessage(storage.getId())
            );

            return;
        }

        if (getData().contains(FAVORITE_REMOVE)) {
            Long id = Long.valueOf(getData().split("=")[1]);
            StorageEntity storage = storageService.getOne(id).orElse(null);

            if (storage == null || !storage.getUserId().equals(user.getId())) {
                return;
            }

            storage.setFavorite(false);
            storageService.update(storage);
            deleteMessage();

            messageService.sendMessage(getChatId(), "❌ Sevimlidan olib tashlandi");

            return;
        }

        if (getData().contains(FAVORITE_REMOVE_MESSAGE)) {
            Long id = Long.valueOf(getData().split("=")[1]);
            StorageEntity storage = storageService.getOne(id).orElse(null);

            if (storage == null || !storage.getUserId().equals(user.getId())) {
                return;
            }

            deleteMessage(user.getId(), callbackQuery.getMessage().getMessageId());
            return;
        }

        if (getData().contains(NOTE_VIEW) && user.getUserAction() == UserAction.NOTE_MENU) {
            Long noteId = Long.valueOf(getData().split("=")[1]);
            NoteEntity note = noteService.getOne(noteId).orElse(null);
            deleteMessage();
            if (note == null) return;

            messageService.sendMessage(
                    getChatId(),
                    """
                            <b>📌 %s</b>
                                                        
                            %s
                            """.formatted(note.getTitle(), note.getContent()),
                    KeyboardService.getNotesButton(noteId)
            );

            return;
        }

        if (getData().contains(ADD_NOTE) && user.getUserAction() == UserAction.NOTE_MENU) {
            user.setUserAction(UserAction.ADD_NOTE_TITLE);
            userService.update(user);

            messageService.sendMessage(
                    getChatId(),
                    "📝 Yangi eslatma uchun sarlavha kiriting:"
            );
            return;
        }

        if (getData().contains(DELETE_NOTE) && user.getUserAction() == UserAction.NOTE_MENU) {
            Long noteId = Long.valueOf(getData().split("=")[1]);
            deleteMessage();
            noteService.delete(noteId);
            List<NoteEntity> notes = noteService.findByUserId(getChatId());
            user.setUserAction(UserAction.NOTE_MENU);
            userService.update(user);

            messageService.sendMessage(
                    getChatId(),
                    "✅ Eslatma o'chirildi!"
            );
            messageService.sendMessage(getChatId(), textService.getNotes(),
                    KeyboardService.getNotes(notes));
            return;
        }

        if (getData().contains(EDIT_NOTE) && user.getUserAction() == UserAction.NOTE_MENU) {
            Long noteId = Long.valueOf(getData().split("=")[1]);


            user.setStep(String.valueOf(noteId));
            user.setUserAction(UserAction.EDIT_NOTE_TITLE);
            userService.update(user);

            messageService.sendMessage(
                    getChatId(),
                    "✏️ Yangi sarlavha kiriting:"
            );

            return;
        }


        // ADMIN PANEL
        if (user.getRole() == UserRole.ADMIN) {
            switch (getData()) {
                case ADD_CHANNEL -> {
                    deleteMessage();
                    user.setUserAction(UserAction.ADD_CHANNEL);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.enterData("Kanal idisini"), KeyboardService.backButton(CALL_MAIN_MENU));
                    return;
                }
                case ADD_START_MESSAGE -> {
                    deleteMessage();
                    user.setUserAction(UserAction.ADD_START_MESSAGE);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.enterData("Xabarni"), KeyboardService.backButton(CALL_MAIN_MENU));
                    return;
                }
                case ADD_ADMIN -> {
                    deleteMessage();
                    user.setUserAction(UserAction.ADD_ADMIN);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.enterData("Admin idisini"), KeyboardService.backButton(CALL_MAIN_MENU));
                    return;
                }
            }


            if (getData().contains(DELETE_CHANNEL) && user.getUserAction() == UserAction.CHANNEL_MENU) {
                Long channelId = Long.valueOf(getData().split("=")[1]);
                deleteMessage();
                channelService.delete(channelId);
                List<ChannelEntity> channels = channelService.getList();
                user.setUserAction(UserAction.CHANNEL_MENU);
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getChooseButton("Kannallardan"), KeyboardService.getChannels(channels));
                return;
            }

            if (getData().contains(DELETE_ADMIN) && user.getUserAction() == UserAction.ADMIN_MENU) {
                Long adminId = Long.valueOf(getData().split("=")[1]);
                deleteMessage();
                Optional<UserEntity> targetUserOptional = userService.getOne(adminId);

                if (targetUserOptional.isEmpty()) {
                    return;
                }

                UserEntity targetUser = targetUserOptional.get();
                targetUser.setRole(UserRole.USER);
                userService.update(targetUser);

                List<UserEntity> adminUsers = userService.findByRole(UserRole.ADMIN);
                user.setUserAction(UserAction.ADMIN_MENU);
                userService.update(user);
                messageService.sendMessage(getChatId(), textService.getChooseButton("Adminlardan"), KeyboardService.getAdmins(adminUsers));
                return;
            }
        }

    }


    public void deleteMessage() {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(getChatId());
            deleteMessage.setMessageId(callbackQuery.getMessage().getMessageId());
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void deleteMessage(Integer messageId) {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(getChatId());
            deleteMessage.setMessageId(messageId);
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void deleteMessage(Long chatId, Integer messageId) {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(chatId);
            deleteMessage.setMessageId(messageId);
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public String getData() {
        return callbackQuery.getData();
    }

    public Long getChatId() {
        return callbackQuery.getMessage().getChatId();
    }

    public String getCallBackQueryId() {
        return callbackQuery.getId();
    }
}