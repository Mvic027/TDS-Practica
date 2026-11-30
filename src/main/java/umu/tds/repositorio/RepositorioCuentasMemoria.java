package umu.tds.repositorio;

import java.util.UUID;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import umu.tds.dominio.CuentaCompartida;

public class RepositorioCuentasMemoria implements RepositorioCuentas {

	private static RepositorioCuentasMemoria instancia = null;
	
	private final Map<UUID,CuentaCompartida> cuentas;

	private RepositorioCuentasMemoria() {
		this.cuentas = new HashMap<>();
	}
	
	public static RepositorioCuentasMemoria getInstancia() {
		if(instancia == null)
			instancia = new RepositorioCuentasMemoria();
		return instancia;
	}

	@Override
	public void guardar(CuentaCompartida cuenta) {
		Objects.requireNonNull(cuenta,"La cuenta no puede ser vacia");
		cuentas.put(cuenta.getId(), cuenta);
	}

	@Override
	public Optional<CuentaCompartida> buscarPorId(UUID id) {
		Objects.requireNonNull(id,"Se necesita un id valido para poder buscar");
		return Optional.ofNullable(cuentas.get(id));
	}

	@Override
	public Optional<CuentaCompartida> buscarPorNombre(String nombre) {
		Objects.requireNonNull(nombre,"Se necesita un nombre para poder buscar");
		return cuentas.values().stream()
							.filter(c -> c.getNombre().equalsIgnoreCase(nombre.trim()))
							.findFirst();
	}

	@Override
	public List<CuentaCompartida> obtenerTodas() {
		return List.copyOf(cuentas.values());
	}

	@Override
	public boolean eliminar(UUID id) {
		Objects.requireNonNull(id,"Se necesita un id valido para poder eliminar");
		return cuentas.remove(id) != null;
	}
	
	
}
