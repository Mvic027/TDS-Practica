package umu.tds.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public abstract class CuentaCompartida {
    private final UUID id;
    private final String nombre;
    private final List<Persona> personas;
    private final List<Gasto> gastos;

    public CuentaCompartida(String nombre, List<Persona> personas) {
        //Valida que 'nombre' no sea null ni blank, y que 'personas' no sea null y tenga al menos 2 elementos.
    	if(nombre==null || nombre.isBlank()) {
    		throw new IllegalArgumentException("El nombre de la cuenta no puede estar vacío");
    	}
    	
    	if(personas == null || personas.size()<2) {
    		throw new IllegalArgumentException("La lista de personas debe contener al menos 2 nombres");
    	}
        // Comprueba que no haya personas nulas ni repetidas (pista: compara personas.size() con new HashSet<>(personas).size()).
    	
    	if (personas.stream().anyMatch(Objects::isNull)) {
    	    throw new IllegalArgumentException("La lista no puede contener personas nulas");
    	}
    	if (new HashSet<>(personas).size() != personas.size()) {
    	    throw new IllegalArgumentException("No puede haber personas repetidas en la cuenta");
    	}
    	
        this.id = UUID.randomUUID();
        this.nombre = nombre.trim();
        // TODO 3: Guarda 'personas' de forma INMUTABLE usando List.copyOf(...)
        this.personas = List.copyOf(personas);
        this.gastos = new ArrayList<>();
    }

    public void registrarGasto(Gasto gasto) {
        Objects.requireNonNull(gasto, "El gasto no puede ser nulo");
        aplicarGasto(gasto);   // si el pagador no es válido lanza excepción antes de tocar nada
        gastos.add(gasto);
    }

    public boolean modificarGasto(UUID idGasto, String concepto, double cuantia,
                                  LocalDate fecha, Categoria categoria, Persona pagador) {
        Objects.requireNonNull(idGasto, "El id del gasto no puede ser nulo");
        Objects.requireNonNull(pagador, "El pagador no puede ser nulo");

        Optional<Gasto> gasto = buscarGasto(idGasto);
        if (gasto.isEmpty())
            return false;

        Persona nuevoPagador = buscarEnCuenta(pagador);   // lanza excepción si no pertenece a la cuenta
        gasto.get().actualizar(concepto, cuantia, fecha, categoria, nuevoPagador);
        recalcularSaldos();
        return true;
    }

    public boolean eliminarGasto(UUID idGasto) {
        Objects.requireNonNull(idGasto, "El id del gasto no puede ser nulo");
        boolean eliminado = gastos.removeIf(g -> g.getId().equals(idGasto));
        if (eliminado)
            recalcularSaldos();
        return eliminado;
    }

    // Suma al pagador lo que ha pagado y reparte la deuda entre los participantes
    private void aplicarGasto(Gasto gasto) {
        Persona pagador = gasto.getPagador()
                .orElseThrow(() -> new IllegalArgumentException("Un gasto en cuenta compartida debe tener pagador"));
        buscarEnCuenta(pagador).actualizarSaldo(gasto.getCuantia());
        repartirDeuda(gasto);
    }

    // Pone todos los saldos a 0 y vuelve a procesar todos los gastos
    private void recalcularSaldos() {
        personas.forEach(Persona::reiniciarSaldo);
        gastos.forEach(this::aplicarGasto);
    }

    private Persona buscarEnCuenta(Persona persona) {
        return personas.stream()
                .filter(p -> p.equals(persona))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El pagador no pertenece a esta cuenta compartida"));
    }

    private Optional<Gasto> buscarGasto(UUID idGasto) {
        return gastos.stream()
                .filter(g -> g.getId().equals(idGasto))
                .findFirst();
    }
    protected abstract void repartirDeuda(Gasto gasto);

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public List<Persona> getPersonas() { return personas; } // Ya es inmutable
    public List<Gasto> getGastos() { return List.copyOf(gastos); }
}