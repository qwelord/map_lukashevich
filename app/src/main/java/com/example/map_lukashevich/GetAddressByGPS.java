package com.example.map_lukashevich;

import android.os.AsyncTask;
import android.widget.TextView;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class GetAddressByGPS extends AsyncTask<Void, Void, String> {
    private TextView textAddress;
    private String coordinates;

    public GetAddressByGPS(String coordinates, TextView textAddress) {
        this.coordinates = coordinates;
        this.textAddress = textAddress;
    }

    @Override
    protected String doInBackground(Void... voids) {
        return fetchAddress();
    }

    @Override
    protected void onPostExecute(String address) {
        if (address != null && !address.isEmpty()) {
            textAddress.setText(address);
        } else {
            textAddress.setText("Адрес не найден");
        }
    }

    private String fetchAddress() {
        try {
            String apiKey = "e9e7be8d-65c7-466a-a548-328e8dcc90dc";
            String urlStr = "https://geocode-maps.yandex.ru/1.x/?apikey=" + apiKey +
                    "&geocode=" + URLEncoder.encode(coordinates, "UTF-8") +
                    "&format=json&lang=ru_RU";
            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder buffer = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            reader.close();

            Gson gson = new Gson();
            AddressResponse response = gson.fromJson(buffer.toString(), AddressResponse.class);
            if (response != null && response.response != null &&
                    response.response.geoObjectCollection != null &&
                    response.response.geoObjectCollection.featureMember != null &&
                    response.response.geoObjectCollection.featureMember.size() > 0) {
                AddressResponse.FeatureMember featureMember = response.response.geoObjectCollection.featureMember.get(0);
                if (featureMember != null && featureMember.geoObject != null &&
                        featureMember.geoObject.metaDataProperty != null &&
                        featureMember.geoObject.metaDataProperty.geocoderMetaData != null) {
                    return featureMember.geoObject.metaDataProperty.geocoderMetaData.text;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}