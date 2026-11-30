package umu.tds.repositorio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import umu.tds.dominio.*;

public interface RepositorioCuentas {

	void guardar(CuentaCompartida cuenta);

	Optional<CuentaCompartida> buscarPorId(UUID id);

	Optional<CuentaCompartida> buscarPorNombre(String nombre);

	List<CuentaCompartida> obtenerTodas();

	boolean eliminar(UUID id);
}
