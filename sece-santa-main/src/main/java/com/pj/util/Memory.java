    package com.pj.util;

    import java.util.HashMap;
    import java.util.Map;

    public class Memory {
        private Memory() {
        }

        private static Map<String, Object> data;

        static {
            data = new HashMap<>();
        }

        public static void put(String key, Object value) {
            data.put(key, value);
        }

        public static Object get(String key) {
            return data.get(key);
        }
    }
