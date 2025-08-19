package com.alura.literatura.service;

public interface IConvierteDatos {
    <T> T convierteDatos(String json, Class<T> clase);
}
