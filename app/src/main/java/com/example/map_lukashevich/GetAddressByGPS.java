package com.example.map_lukashevich;

import android.os.AsyncTask;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class GetAddressByGPS extends AsyncTask<Void, Void, Void> {
    private TextView textAddress;
    private String coordinates;

    public GetAddressByGPS(String coordinates, TextView textAddress) {
        this.coordinates = coordinates;
        this.textAddress = textAddress;
    }

    @Override
    protected void onPostExecute(Void result) {
        textAddress.setText(coordinates);
    }

    @Override
    protected Void doInBackground(Void... voids) {
        get();
        return null;
    }

    private void get() {
        try {
            String token = "0023e8e8-d380-4f5c-8e27-f8ed155cbe10";
            String url = "https://geocode-maps.yandex.ru/1/7?api=1&lang=ru_RU";
            URL urlObj = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) urlObj.openConnection();
            connection.setRequestProperty("appid", "AIzaSyB7XgXgXgXgXgXgXgXgXgXgXgX");
            connection.connect();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuffer buffer = new StringBuffer();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            textAddress.setText(buffer.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}