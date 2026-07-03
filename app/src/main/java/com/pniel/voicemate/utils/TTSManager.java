package com.pniel.voicemate.manager;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public class TTSManager {

    private TextToSpeech textToSpeech;

    public TTSManager(Context context){

        textToSpeech = new TextToSpeech(context,status -> {

            if(status == TextToSpeech.SUCCESS){

                textToSpeech.setLanguage(new Locale("id","ID"));
                textToSpeech.setSpeechRate(1.0f);

            }

        });

    }

    public void speak(String text){

        if(textToSpeech!=null){

            textToSpeech.speak(
                    text,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "VOICE_MATE");

        }

    }

    public void stop(){

        if(textToSpeech!=null){

            textToSpeech.stop();
            textToSpeech.shutdown();

        }

    }

}