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
float distanciam(float x, float y, float xCentro, float yCentro) {
    float R=6378.0;
    float IncrX=(xCentro-x)*(M_PI/180);
    float IncrY=(yCentro-y)*(M_PI/180);
    float pri=pow(sin(IncrX/2),2)+(cos(x*(M_PI/180))*cos(xCentro*(M_PI/180))*pow(sin(IncrY/2),2));
    float seg=2*atan2(sqrt(pri),sqrt(1-pri));
    return R*seg;
}
int main() {
try {
    VuelaFlight vu1;
    long int c=0;
    cout<<"Programa de prueba: "<<endl;
    //programa de prueba 1


    std::ifstream is;
    std::stringstream columnas;
    std::string fila;
    float latMin=185,latMax=-185,lonMin=185,lonMax=-185;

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
                if(latitud>latMax){
                    latMax=latitud;
                }else{
                    if(latitud<latMin){
                        latMin=latitud;
                    }
                }
                if(longitud>lonMax){
                    lonMax=longitud;
                }else{
                    if(longitud<lonMin){
                        lonMin=longitud;
                    }
                }
                fila = "";
                columnas.clear();
                UTM u(latitud,longitud);
                vu1.addNuevoAeropuerto(id, iata, tipo, nombre,u, continente, iso_pais);
                c++;
            }
        }

        is.close();
        
        cout<<"Se han cargado "<<c<< " aeropuertosID"<<endl;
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
    vu1.cargarMalla(lonMin,latMin,lonMax,latMax);
    vu1.rellenaMalla();
    cout<<"====[Practica 5]===="<<endl;
    vu1.datosMalla();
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
    cout<<"====[Practica 6]===="<<endl;
    cout<<"Aeropuertos en 300km de Jaen: "<<endl;
    std::vector<Aeropuerto*> v1=vu1.buscarAeropuertosRadio(UTM(37.7692200,-3.7902800),300);
    std::string masCercano;
    float dist=300;
    for(int i=0;i<v1.size();i++){
        float dist2= distanciam(37.7692200,-3.7902800,(v1[i])->getY(),(v1[i])->getX());
        if(dist2<dist){
            dist=dist2;
            masCercano=v1[i]->getNombre();
        }
    }
    cout<<"Jaen tiene "<<v1.size()<<" aeropuertos en un radio de 300 kilometros"<<endl;
    cout<<"Aeropuerto más cercano a Jaen es: "<<masCercano<<" a "<<dist<<" Kilometros"<<endl;
    std::vector<Aeropuerto*> v2;
    v2=vu1.buscarAeropuertosRadio(UTM(51.487821,-0.293716),400);//coordenadas obtenidas usando la pagina que proporcionan en la practica
    cout<<"Hay "<<v2.size()<<" Aeropuertos a 400 kilometros de Londres"<<endl;
    std::vector<Aeropuerto*> v3;
    v3=vu1.buscarAeropuertosRadio(UTM(45.465921,12.246662),400);//coordenadas obtenidas usando la pagina que proporcionan en la practica
    cout<<"Hay "<<v3.size()<<" Aeropuertos a 400 kilometros de Venecia"<<endl;
    cout<<"Por tanto Londres concentra mas aeropuertos en un radio de 400 kilometros"<<endl;

}catch(const std::exception &e){
    cerr<<e.what()<<endl;
}

    return 0;
}
