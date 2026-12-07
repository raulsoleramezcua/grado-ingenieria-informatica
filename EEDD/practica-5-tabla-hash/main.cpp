/** @author Raúl Soler Amezcua rsa00017@red.ujaen.es */
#include <iostream>
using namespace std;
#include <vector>
#include <stdlib.h>
#include <time.h>
#include <algorithm>
#include <fstream>
#include <string>
#include <sstream>
#include <exception>
#include <list>
#include <set>
#include "VuelaFlight.h"
int main() {
    //ajuste de la tabla
    cout<<"Ajuste de la tabla: "<<endl;

    VuelaFlight prueba1;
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

    is.open("../aeropuertos_v3.csv"); //carpeta de proyecto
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
                prueba1.addNuevoAeropuerto(id, iata, tipo, nombre,u, continente, iso_pais);
            }
        }

        is.close();

    } else {
        std::cout << "Error de apertura en archivo" << std::endl;
    }
    prueba1.mostrarEstadoTabla();
    //prueba de rendimiento
    cout<<"Prueba de rendimiento: "<<endl;
    VuelaFlight prueba2;
    std::vector<Aeropuerto*> v=prueba2.getAeropuertos();
    clock_t t_ini =clock();
    for(int i=0;i<1000000;i++){
        prueba2.buscarAeropuerto(v[(rand()%v.size())]->getIata());
    }
    std::cout<<"Tiempo de busqueda tabla hash: "<<((clock()-t_ini)/(float) CLOCKS_PER_SEC)<<" SEGS"<<endl;
    std::map<std::string,Aeropuerto> maprueba;
    for(int i=0;i<v.size();i++){
        maprueba[v[i]->getIata()]=*(v[i]);
    }
    t_ini=clock();
    for(int i=0;i<1000000;i++){
        maprueba.find(v[(rand()%v.size())]->getIata());
    }
    std::cout<<"Tiempo de busqueda mapa: "<<((clock()-t_ini)/(float) CLOCKS_PER_SEC)<<" SEGS"<<endl;

    VuelaFlight vu1;
    long int c=0;
try {
    cout<<"Programa de prueba: "<<endl;
    //programa de prueba 1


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

    is.open("../aeropuertos_v3.csv"); //carpeta de proyecto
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
    vu1.cargarVuelos("../infovuelos_v1.csv");
    vu1.mostrarEstadoTabla();
    Aeropuerto *aero;
    aero=vu1.buscarAeropuerto("00AS");
    cout<<"Iata: "<<(*aero).getIata()<<endl;
    cout<<"Identificador: "<<(*aero).getId()<<endl;
    cout<<"Nombre: "<<(*aero).getNombre()<<endl;
    cout<<"Continente: "<<(*aero).getContinente()<<endl;
    cout<<"Iso Pais: "<<(*aero).getIsopais()<<endl;
    cout<<"Tipo: "<<(*aero).getTipo()<<endl;
    cout<<"Borrando..."<<endl;
    vu1.eliminarAeropuerto("00AS");
    Aeropuerto *busca;
    cout<<"Buscando..."<<endl;
    busca=vu1.buscarAeropuerto("00AS");
    if(!busca){
        cout<<"Aeropuerto no encontrado"<<endl;
    }
    cout<<"Insertando de nuevo..."<<endl;
    vu1.addNuevoAeropuerto("322127","00AS","small_airport","Fulton Airport",UTM(34.9428028,-97.818019),"NA","US");
    cout<<"Comprobando colisiones..."<<endl;
    vu1.mostrarEstadoTabla();
    vu1.eliminarAeropuertoInactivo();
    vu1.mostrarEstadoTabla();
}catch(const std::exception &e){
    cerr<<e.what()<<endl;
}

    return 0;
}
