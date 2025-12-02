package com.example.myapplication.Activity;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.media.MediaPlayer;

import android.os.Build;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.Bean.WordInfo;
import com.example.myapplication.R;
import com.example.myapplication.http.BuildPath;
import com.example.myapplication.http.GetWordInfoAPI;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class danciinfoActivity extends AppCompatActivity {
    private static final String TAG = "danciinfoActivity";
    //
    //
    private int type;
    //
    private ImageView fanhui;
    private TextView word_info;
    private TextView shiyi_info;
    private TextView info_yb_uk;
    private TextView info_yb_us;

    private TextView liju;
    private final MediaPlayer mMediaPlayerus = new MediaPlayer();
    private final MediaPlayer mMediaPlayeruk = new MediaPlayer();
    private String Word = "body";

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_danciinfo);
        init();
        initplayer();
    }
    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    protected void onStart() {
        super.onStart();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://openapi.youdao.com/v2/dict/")
                .build();
        GetWordInfoAPI service = retrofit.create(GetWordInfoAPI.class);
        Call<ResponseBody> task = service.getJson(BuildPath.getwordpath(Word,"auto","auto"));
        Log.i("path---------",BuildPath.getwordpath(Word,"auto","auto"));
        task.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                Log.i(TAG,"info=========>"+response.code());
                if(response.code()== HttpURLConnection.HTTP_OK){
                    try {
                        String result = response.body().string();
                        WordInfo info = new WordInfo();
                        info = parseDiffJson(result);
                        updateUI(info);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG,"error =========>"+t.toString());
            }
        });
    }

    public void init(){
        word_info = (TextView)findViewById(R.id.info_word);
        shiyi_info =(TextView)findViewById(R.id.info_shiyi);
        info_yb_uk = (TextView)findViewById(R.id.info_yb_uk);
        info_yb_us = (TextView)findViewById(R.id.info_yb_us);

        liju = (TextView)findViewById(R.id.info_liju);
        Bundle bundle = getIntent().getExtras();
        Word = bundle.getString("word");
        type = bundle.getInt("type");
        word_info.setText(Word);
    }
    public WordInfo parseDiffJson(String json) {
        WordInfo info = new WordInfo();
        try {
            JSONObject jsonObject1 = new JSONObject(json);
            // Check for error code if present
            if(jsonObject1.has("errorCode")){
                String errorCode = jsonObject1.getString("errorCode");
                if(!"0".equals(errorCode)){
                    Log.e(TAG, "API Error: " + errorCode);
                }
            }

            if(jsonObject1.has("translation")){
                JSONArray translation = jsonObject1.getJSONArray("translation");
                if(translation.length() > 0){
                    info.setTranslate(translation.getString(0));
                }
            }

            Map<String, JSONArray> wordMap = new HashMap<>();
            if(jsonObject1.has("web")){
                JSONArray web = jsonObject1.getJSONArray("web");
                for(int i = 0;i<web.length();i++){
                    JSONObject jvalue = web.getJSONObject(i);
                    if(jvalue.has("value") && jvalue.has("key")){
                        JSONArray x = jvalue.getJSONArray("value");
                        String key = jvalue.getString("key");
                        wordMap.put(key,x);
                    }
                }
            }
            info.setWord(wordMap);

            if(jsonObject1.has("basic")){
                JSONObject basic = jsonObject1.getJSONObject("basic");
                if(basic.has("us-phonetic")){
                     info.setUs_phonetic(basic.getString("us-phonetic"));
                }
                if(basic.has("uk-phonetic")){
                     info.setUk_phonetic(basic.getString("uk-phonetic"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "JSON Parse Error: " + e.getMessage());
        }
        return info;
    }

    public void updateUI(WordInfo info){
        if(info == null) return;

        String translate = info.getTranslate();
        if(translate == null || translate.isEmpty()){
            shiyi_info.setText(Word != null ? Word : "暂无数据");
            info_yb_us.append("暂无");
            info_yb_uk.append("暂无");
            liju.setText("暂无例句");
        }
        else{
            shiyi_info.setText(translate);
            
            String us = info.getUs_phonetic();
            info_yb_us.append(us != null ? us : "暂无");
            
            String uk = info.getUk_phonetic();
            info_yb_uk.append("\t\t英式" + (uk != null ? uk : "暂无"));

            Map<String, JSONArray> wordMap = info.getWord();
            if(wordMap != null && !wordMap.isEmpty()){
                for (Map.Entry<String, JSONArray> entry : wordMap.entrySet()){
                    liju.append("\n\n"+entry.getKey()+"\n");
                    if(entry.getValue() != null){
                        liju.append(entry.getValue().toString()
                                .replace("\"","")
                                .replace("[","")
                                .replace("]",""));
                    }
                }
            } else {
                 liju.append("\n\n暂无更多例句");
            }
        }
    }
    public void getback() {
        if (type == 0) {

        } else if (type == 1) {

        } else {

        }
    }
    public void initplayer(){
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    mMediaPlayerus.setDataSource(BuildPath.getUsvoicepath(word_info.getText().toString()));
                    mMediaPlayeruk.setDataSource(BuildPath.getUkvoicepath(word_info.getText().toString()));
                    mMediaPlayeruk.prepare();
                    mMediaPlayerus.prepare();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        }).start();

    }
    public void playVoice(View v) {
        switch (v.getId()){
            case R.id.info_voice_us:
                mMediaPlayerus.start();
                break;
            case R.id.info_voice_uk:
                mMediaPlayeruk.start();
                break;
        }
    }
}