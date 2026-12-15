package cl.examen.lavaya.dao;

import cl.examen.lavaya.model.Encargo;

import java.util.List;

public interface EncargoDAO {

    List<Encargo> obtenerTodos() throws PersistenciaException;

    void insertar(Encargo encargo) throws PersistenciaException;

    void actualizar(Encargo encargo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
