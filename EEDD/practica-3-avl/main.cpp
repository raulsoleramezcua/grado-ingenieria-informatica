/** @author Raúl Soler Amezcua rsa00017@red.ujaen.es */
#include <iostream>
using namespace std;
#include "VDinamico.h"
#include <stdlib.h>
#include <time.h>
#include <fstream>
#include <string>
#include <sstream>
#include <exception>
#include "ListaEnlazada.h"
#include "VuelaFlight.h"
int main() {

    //programa de prueba

    VuelaFlight vu1;
    long int c=0;
try {
    std::ifstream is;
    std::stringstream columnas;
    std::string fila;

    std::string id = "";
    std::string iata = "";
    std::string tipo = "";
    std::string nombre = "";
    std::string latitud_str = "";
    std::string longitud_str = "";
    std::string continente = "";
    std::string iso_pais = "";

    float latitud, longitud;

    is.open("../aeropuertos_v2.csv"); //carpeta de proyecto
    if (is.good()) {

        //Descarto la primera línea
        getline(is,fila);
        while (getline(is, fila)) {

            //¿Se ha leído una nueva fila?
            if (fila != "") {

                columnas.str(fila);

                //formato de fila: id;iata;tipo;nombre;latitud;longitud;continente;iso_pais

                getline(columnas, id, ';'); //leemos caracteres hasta encontrar y omitir ';'
                getline(columnas, iata, ';');
                getline(columnas, tipo, ';');
                getline(columnas, nombre, ';');
                getline(columnas, latitud_str, ';');
                getline(columnas, longitud_str, ';');
                getline(columnas, continente, ';');
                getline(columnas, iso_pais, ';');

                //  Transformamos la latitud y longitud a float
                latitud = std::stof(latitud_str);
                longitud = std::stof(longitud_str);
                fila = "";
                columnas.clear();
                UTM u(latitud,longitud);
                vu1.addNuevoAeropuerto(id, iata, tipo, nombre,u, continente, iso_pais);
                c++;
            }
        }

        is.close();
        
        cout<<"Se han cargado "<<c<< " aeropuertos"<<endl;
    } else {
        std::cout << "Error de apertura en archivo" << std::endl;
    }
    vu1.ordenaAeropuertos();


    std::string _id="";
    std::string icao="";
    std::string _nombre="";
    std::string pais="";
    std::string _activo="";
    c=0;
    is.open("../aerolineas_v1.csv");
    if(is.good()){
        getline(is,fila);
        while(getline(is,fila)){
            if(fila!=""){
                columnas.str(fila);

                getline(columnas,_id,';');
                getline(columnas,icao,';');
                getline(columnas,_nombre,';');
                getline(columnas,pais,';');
                getline(columnas,_activo,';');

                unsigned int ida=stoi(_id);
                bool activo;
                if(_activo=="Y"){
                    activo=true;
                }else{
                    activo=false;
                }

                fila="";
                columnas.clear();

                vu1.addNuevaAerolinea(ida,icao,_nombre,pais,activo);
                c++;
            }
        }
        is.close();

        cout<<"se han cargado "<<c<<" aerolíneas"<<endl;
    }else{
        cout<<"Error de apertura en archivo"<<endl;
    }




    std::string linea = "";
    std::string origen = "";
    std::string destino = "";
    c=0;

    is.open("../rutas_v1.csv"); //carpeta de proyecto
    if (is.good()) {

        //Descarto la primera línea
        getline(is,fila);
        while (getline(is, fila)) {

            //¿Se ha leído una nueva fila?
            if (fila != "") {

                columnas.str(fila);

                //formato de fila: id;iata;tipo;nombre;latitud;longitud;continente;iso_pais

                getline(columnas, linea, ';'); //leemos caracteres hasta encontrar y omitir ';'
                getline(columnas, origen, ';');
                getline(columnas, destino, ';');
                fila = "";
                columnas.clear();
                vu1.addNuevaRuta(origen,destino,linea);
                c++;
            }
        }

        is.close();

        cout<<"Se han cargado "<<c<< " rutas"<<endl;
    } else {
        std::cout << "Error de apertura en archivo" << std::endl;
    }
    Aerolinea *Ryanair;
    Ryanair=vu1.buscaAerolinea("RYR");
    cout<<"=======[Datos de la Aerolinea Ryanair]======="<<endl;
    cout<<"Id: "<<Ryanair->getId()<< " --Nombre: "<<Ryanair->getNombre()<<" --Pais: "<<Ryanair->getPais()<<" --Icao: "<<Ryanair->getIcao()<<endl;


    VDinamico<Aerolinea*> aeroActivas=vu1.buscaAerolineasActivas();
    cout<<"=======[Aerolineas Activas]======="<<endl;
        for(int i=0;i<aeroActivas.tamlog();i++){
            cout<<"Nombre: "<<aeroActivas[i]->getNombre()<<endl;
        }
    cout<<"Aerolineas activas: "<<aeroActivas.tamlog()<<endl;



    VDinamico<Aeropuerto*> aeropuertos;
    Aerolinea *iberia=vu1.buscaAerolinea("IBE");
    aeropuertos=iberia->getAeropuertosOrig();
    cout<<"=======[Aeropuertos de origen de Iberia Airlines]======="<<endl;
    for(int i=0; i < aeropuertos.tamlog(); i++){
        cout << "Nombre Origen: " << aeropuertos[i]->getNombre() << endl;
    }
    cout<<"Aeropuertos con Origen operados por Iberia Airlines: "<<aeropuertos.tamlog()<<endl;



    cout<<"=======[Rutas de Iberia Airlines con Origen Malaga]======="<<endl;
    VDinamico<Ruta*> AGP;
    AGP=iberia->getRutasdeAeropuerto("AGP");
    for(int i=0;i<AGP.tamlog();i++){
        if(AGP[i]->getOrigen()->getIata()=="AGP"){
            cout<<"Origen: "<<AGP[i]->getOrigen()->getNombre()<<" --Destino: "<<AGP[i]->getDestino()->getNombre()<<endl;
        }
    }
    cout<<"Rutas operadas por Iberia con Origen Malaga: "<<AGP.tamlog();
}catch(const std::exception &e){
    cerr<<e.what()<<endl;
}

    return 0;
}
