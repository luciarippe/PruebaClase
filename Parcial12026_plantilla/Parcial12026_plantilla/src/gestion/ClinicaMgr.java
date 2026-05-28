package gestion;

import dominio.*;
import excepciones.*;
import uy.edu.um.tad.list.MyLinkedListImpl;
import uy.edu.um.tad.list.MyList;
import uy.edu.um.tad.queue.EmptyQueueException;
import uy.edu.um.tad.queue.MyQueue;
import uy.edu.um.tad.queue.MyQueueImpl;
import uy.edu.um.tad.stack.EmptyStackException;
import uy.edu.um.tad.stack.MyStack;
import uy.edu.um.tad.stack.MyStackImpl;


public class ClinicaMgr implements ClinicaMgt {

    private MyList<Paciente> pacientes;
    private MyQueue<SolicitudTurno> turnosSolicitados;
    private MyStack<Turno> turnosPendientes;
    private MyList<Turno> turnosAtendidos;
    private MyList<Turno> historialTurnos;
    private int idTurnos;

    public ClinicaMgr() {
        this.pacientes = new MyLinkedListImpl<>();
        this.turnosSolicitados = new MyQueueImpl<>();
        this.turnosPendientes = new MyStackImpl<>();
        this.turnosAtendidos = new MyLinkedListImpl<>();
        this.historialTurnos = new MyLinkedListImpl<>();
        this.idTurnos = 0;
    }

    @Override
    public void registrarPaciente(String cedula, String nombre, String telefono)
            throws PacienteYaExiste {
        for (int i=0; i< pacientes.size();i++){
            Paciente actual = pacientes.get(i);
            if (actual.getCedula().equals(cedula)){
                throw new PacienteYaExiste("El paciente ya existe");
            }
        }

        Paciente nuevo = new Paciente(cedula, nombre, telefono);
        pacientes.add(nuevo);
    }

    @Override
    public void solicitarTurno(String cedula, String especialidad)
            throws PacienteNoExiste {

        Boolean existe = null;
        Paciente paciente = null;

        for (int i=0; i< pacientes.size();i++){
            Paciente actual = pacientes.get(i);
            if (actual.getCedula().equals(cedula)){
                existe = true;
                paciente = actual;
            }
        }

        if (existe == false){
            throw new PacienteNoExiste("El paciente no esta registrado");
        }

        SolicitudTurno solicitud = new SolicitudTurno(paciente, especialidad);
        turnosSolicitados.enqueue(solicitud);

    }

    @Override
    public Turno llamarProximoPaciente() // CREAMOS EL TURNO
            throws NoHayPacientesEsperando {
        if (turnosSolicitados.isEmpty() == true){
            throw new NoHayPacientesEsperando("No hay pacientes esperando");
        }

        try {
            SolicitudTurno solicitud = turnosSolicitados.dequeue();
            Paciente paciente = solicitud.getPaciente();
            String especialidad = solicitud.getEspecialidad();

            Turno nuevoTurno = new Turno(idTurnos, paciente, especialidad);
            idTurnos++;
            turnosPendientes.push(nuevoTurno);

            return nuevoTurno;

        } catch (EmptyQueueException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Turno atenderProximoTurno()
            throws NoHayTurnosPendientes {

        if (turnosPendientes.isEmpty() == true){
            throw new NoHayTurnosPendientes("No hay turnos pendientes");
        }

        try {
            Turno proximoTurno = turnosPendientes.pop();
            turnosAtendidos.add(proximoTurno);
            proximoTurno.setEstado("ATENDIDO");
            return proximoTurno;

        } catch (EmptyStackException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void cerrarTurno(Turno turno, String resolucion) {
        //intente con remove pero algo me daba error, por eso hice lo de recorrer

        for (int i=0; i<turnosAtendidos.size();i++){

            Turno actual = turnosAtendidos.get(i);

            if (actual.equals(turno) == true){ //re-defini equals en Turno
                Turno turnoCerrado = turnosAtendidos.remove(i);
                turnoCerrado.setResolucion(resolucion);
                turnoCerrado.setEstado("CERRADO");
                historialTurnos.add(turnoCerrado);
                break;
            }
        }
    }

    @Override
    public Turno consultarTurnoAtendido(int idTurno) {
        for (int i=0; i<historialTurnos.size();i++){
            Turno actual = historialTurnos.get(i);
            if(actual.getIdTurno() == idTurno){
                return actual;
            }
        }
        return null;
    }

    @Override
    public Turno buscarTurnoPendiente(int idTurno) {
        MyStack<Turno> auxiliar = new MyStackImpl<>();

        for (int i=0; i<turnosPendientes.size();i++){
            Turno actual = null;
            try {
                actual = turnosPendientes.pop();
            } catch (EmptyStackException e) {
                throw new RuntimeException(e);
            }
            auxiliar.push(actual);
            if(actual.getIdTurno() == idTurno){
                for(int j=0; j< auxiliar.size();j++){
                    Turno devolver = null;
                    try {
                        devolver = auxiliar.pop();
                    } catch (EmptyStackException e) {
                        throw new RuntimeException(e);
                    }
                    turnosPendientes.push(devolver);
                }
                return actual;
            }
        }

        return null;

    }

    @Override
    public void mostrarHistorial() {
        for(int i=0;i<historialTurnos.size();i++){
            Turno actual = historialTurnos.get(i);
            System.out.println("id turno: " + actual.getIdTurno() + ", Cedula: " + actual.getPaciente().getCedula() + ", Nombre: " + actual.getPaciente().getNombre() + ", Especialidad: " + actual.getEspecialidad() + ", Estado: " + actual.getEstado() + ", Resolucion: " + actual.getResolucion());
        }
    }

}
