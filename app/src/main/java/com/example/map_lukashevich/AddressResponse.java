package com.example.map_lukashevich;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AddressResponse {
    public Response response;

    public static class Response {
        @SerializedName("GeoObjectCollection")
        public GeoObjectCollection geoObjectCollection;
    }

    public static class GeoObjectCollection {
        @SerializedName("featureMember")
        public List<FeatureMember> featureMember;
    }

    public static class FeatureMember {
        @SerializedName("GeoObject")
        public GeoObject geoObject;
    }

    public static class GeoObject {
        @SerializedName("metaDataProperty")
        public MetaDataProperty metaDataProperty;
    }

    public static class MetaDataProperty {
        @SerializedName("GeocoderMetaData")
        public GeocoderMetaData geocoderMetaData;
    }

    public static class GeocoderMetaData {
        public String text;
    }
}