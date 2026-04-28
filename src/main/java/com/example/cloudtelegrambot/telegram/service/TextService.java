package com.example.cloudtelegrambot.telegram.service;

import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.entity.statisticMap.StatisticMap;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

@Service
public class TextService {
    private static final SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyy HH:mm:ss");
    public static final DecimalFormat decimalFormat = new DecimalFormat("#,###.##");

    public String getCheckChannelText() {
        return "\u2705 Obuna bo'ldim";
    }

    public String getChooseChannelText() {
        return "<b>\u2757\uFE0F Botdan foydalanish uchun quyidagi kannallarga obuna bo'ling!</b>";
    }

    public String getJoinChannelText() {
        return "\u2795 Obuna bo'lish";
    }

    public String getStatistic(StatisticMap entity) {
        return ("<b>\uD83D\uDCCA Bot statistikasi</b>" +
                "\n\nJami foydalanuvchilar: <b>%s - ta</b>" +
                "\nFaol foydalanuvchilar: <b>%s - ta</b>" +
                "\nO'chirilgan foydalanuvchilar: <b>%s - ta</b>" +
                "\nBloklangan foydalanuvchilar: <b>%s - ta</b>" +
                "\nPremium foydalanuvchilar: <b>%s - ta</b>"
        )
                .formatted(
                        decimalFormat.format(entity.getAll_user_count()),
                        decimalFormat.format(entity.getActive_user_count()),
                        decimalFormat.format(entity.getDeleted_user_count()),
                        decimalFormat.format(entity.getBlock_user_count()),
                        decimalFormat.format(entity.getPremium_user_count())
                );
    }


    public String enterData(String data) {
        return "✍\uFE0F %s kiriting: ".formatted(data);
    }


    public String startMessage() {
        return """
                <b>\uD83D\uDC4B Assalomu alaykum!

                ☁️ Cloud Bot’ga xush kelibsiz

                Bu bot orqali siz:
                \uD83D\uDDBC Rasmlar, videolar va filelarni saqlaysiz
                \uD83D\uDCDD Eslatmalar yozasiz
                \uD83D\uDD17 Linklarni saqlaysiz
                \uD83D\uDD10 Parollarni xavfsiz himoyalaysiz</b>""";
    }

    public String getChooseButton(String targetName) {
        return "<b>\uD83D\uDC47 Quyidagi <b>%s</b> birini tanlang: </b>".formatted(targetName);
    }

    public String getSaveButtonText() {
        return "\uD83D\uDCE5 Saqlash";
    }


    public String getDownloadButtonText() {
        return "\uD83D\uDCC2 Yuklash";
    }

    public String getRemindersButtonText() {
        return "\uD83D\uDCDD Eslatmalar";
    }

    public String getDeleteButtonText() {
        return "\uD83D\uDDD1 O'chirish";
    }

    public String getFavouriteButtonText() {
        return "⭐️ Sevimlilar";
    }

    public String getStatisticsButtonText() {
        return "\uD83D\uDCCA Statistika";
    }

    public String getSendSavedThings(String type) {
        return "<b>%s yuboring</b>".formatted(type);
    }

    public String getNotes() {
        return """
                🗒 Sizning eslatmalaringiz
                            
                Quyidagi eslatmalardan birini tanlang 👇
                """;
    }

    public String getHelp() {
        return "\uD83D\uDE4B\u200D♂\uFE0F Yordam";
    }

    public String getHelpText() {
        return """
                <b>🤖 Botdan foydalanish bo‘yicha qo‘llanma</b>
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>📥 SAQLASH</b>
                • Rasm, video, audio yoki fayl yuborasiz
                • Bot avtomatik saqlaydi
                • Keyinchalik “Sevimlilar” bo'limiga qo‘shishingiz mumkin
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>📤 YUKLASH</b>
                • Saqlangan fayllaringizni ko‘rish
                • Turi bo‘yicha ajratilgan:
                  🖼 Rasm
                  🎬 Video
                  🎵 Audio
                  📄 Fayl
                  🔑 Parol
                                
                • Har bir bo‘limda oxirgi yuklanganlar chiqadi
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>🗒 ESLATMALAR</b>
                • Shaxsiy yozuvlar yaratish
                • Sarlavha + matn bilan saqlanadi
                • Tahrirlash va o‘chirish mumkin
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>⭐ SEVIMLILAR</b>
                • Yoqqan fayllarni saqlash
                • Keyin tez topib ishlatish
                • Har bir tur alohida ko‘rsatiladi
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>🗑 O‘CHIRISH</b>
                • Saqlangan fayllarni o‘chirish
                • Turi va vaqti bo‘yicha boshqariladi
                • Oson va tez ishlaydi
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>📊 STATISTIKA</b>
                • Saqlangan fayllar soni
                • Bugun / 7 kun / 30 kun statistikasi
                • Rasm, video, audio bo‘yicha alohida
                                
                ━━━━━━━━━━━━━━━━━━
                                
                <b>📞 YORDAM</b>
                👉 Admin bilan bog‘lanish ➡️ <a href="https://t.me/millionerdasturchi">ADMIN</a>
                """;
    }

    public String enterPassword() {
        return "<b>\uD83D\uDD10 Parolni kiriting</b>";
    }

    public String getWrongPassword() {
        return "<b>🔐 Parol noto‘g‘ri, qayta urinib ko‘ring</b>";
    }

}
