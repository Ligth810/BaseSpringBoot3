package com.example.common.sms.core.dao;

public interface SmsDao {
    void set(String var1, Object var2, long var3);

    void set(String var1, Object var2);

    Object get(String var1);

    Object remove(String var1);

    void clean();
}
