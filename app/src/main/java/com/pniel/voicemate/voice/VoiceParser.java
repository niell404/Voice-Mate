package com.pniel.voicemate.voice;

public class VoiceParser {

    public static VoiceResult parse(String command){

        command = command.toLowerCase().trim();

        //====================
        // NOTE
        //====================

        if(command.startsWith("catat ")){

            String isi = command.replaceFirst("catat","").trim();

            return new VoiceResult(
                    VoiceAction.NOTE,
                    isi);

        }

        if(command.startsWith("catatkan ")){

            String isi = command.replaceFirst("catatkan","").trim();

            return new VoiceResult(
                    VoiceAction.NOTE,
                    isi);

        }

        if(command.startsWith("buat catatan ")){

            String isi = command.replaceFirst("buat catatan","").trim();

            return new VoiceResult(
                    VoiceAction.NOTE,
                    isi);

        }

        if(command.startsWith("tambah catatan ")){

            String isi = command.replaceFirst("tambah catatan","").trim();

            return new VoiceResult(
                    VoiceAction.NOTE,
                    isi);

        }

        //====================
        // OPEN
        //====================

        if(command.contains("buka notes") ||
                command.contains("buka catatan")){

            return new VoiceResult(
                    VoiceAction.OPEN_NOTE,
                    "");

        }

        if(command.contains("buka jadwal")){

            return new VoiceResult(
                    VoiceAction.OPEN_SCHEDULE,
                    "");

        }

        if(command.contains("buka profil")){

            return new VoiceResult(
                    VoiceAction.OPEN_PROFILE,
                    "");

        }

        //====================
        // READ
        //====================

        if(command.contains("bacakan catatan")){

            return new VoiceResult(
                    VoiceAction.READ_NOTE,
                    "");

        }

        //====================
        // DELETE
        //====================

        if(command.contains("hapus catatan terakhir")){

            return new VoiceResult(
                    VoiceAction.DELETE_NOTE,
                    "");

        }

        //====================
        // SYSTEM
        //====================

        if(command.contains("jam berapa")){

            return new VoiceResult(
                    VoiceAction.TIME,
                    "");

        }

        if(command.contains("tanggal")){

            return new VoiceResult(
                    VoiceAction.DATE,
                    "");

        }

        return new VoiceResult(
                VoiceAction.UNKNOWN,
                command);

    }

}