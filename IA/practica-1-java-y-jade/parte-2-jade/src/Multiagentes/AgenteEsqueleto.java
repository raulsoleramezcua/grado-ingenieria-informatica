package Multiagentes;

import jade.core.Agent;
import jade.wrapper.ControllerException;

public class AgenteEsqueleto extends Agent {
    //Variables

    protected void setup(){


        System.out.println("Se inicia la ejecución del agente: "+this.getName());
        try {
            System.out.println("Hola compañeros de IA,soy "+this.getLocalName()+".Acabo de iniciar mi " +
                    "ejecución estoy en "+this.getContainerController().getContainerName()+" y mi estado es " +
                    this.getAgentState());
        } catch (ControllerException e) {
            throw new RuntimeException(e);
        }
    }

    protected void takeDown(){



        System.out.println("Finaliza la ejecucion del agente: "+this.getName());
    }



}
