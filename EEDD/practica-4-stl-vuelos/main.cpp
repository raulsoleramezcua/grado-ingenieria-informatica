/** @author Raúl Soler Amezcua rsa00017@red.ujaen.es */
#include <iostream>
using namespace std;
#include <vector>
#include <stdlib.h>
#include <time.h>
#include <fstream>
#include <string>
#include <sstream>
#include <exception>
#include <list>
#include <set>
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
    vu1.cargarVuelos("../infovuelos_v1.csv");
    cout<<"================[PRACTICA 3]================"<<endl<<endl;

    Aerolinea *Ryanair;
    Ryanair=vu1.buscaAerolinea("RYR");
    cout<<"=======[Datos de la Aerolinea Ryanair]======="<<endl;
    cout<<"Id: "<<Ryanair->getId()<< " --Nombre: "<<Ryanair->getNombre()<<" --Pais: "<<Ryanair->getPais()<<" --Icao: "<<Ryanair->getIcao()<<endl;


    std::vector<Aerolinea*> aeroActivas=vu1.buscaAerolineasActivas();
    cout<<"=======[Aerolineas Activas]======="<<endl;
        for(int i=0;i<aeroActivas.size();i++){
            cout<<"Nombre: "<<aeroActivas[i]->getNombre()<<endl;
        }
    cout<<"Aerolineas activas: "<<aeroActivas.size()<<endl;



    std::vector<Aeropuerto*> aeropuertos;
    Aerolinea *iberia=vu1.buscaAerolinea("IBE");
    aeropuertos=iberia->getAeropuertosOrig();
    cout<<"=======[Aeropuertos de origen de Iberia Airlines]======="<<endl;
    for(int i=0; i < aeropuertos.size(); i++){
        cout << "Nombre Origen: " << aeropuertos[i]->getNombre() << endl;
    }
    cout<<"Aeropuertos con Origen operados por Iberia Airlines: "<<aeropuertos.size()<<endl;



    cout<<"=======[Rutas de Iberia Airlines con Origen Malaga]======="<<endl;
    std::vector<Ruta*> AGP;
    AGP=iberia->getRutasdeAeropuerto("AGP");
    unsigned int c1=0;
    for(int i=0;i<AGP.size();i++){
        if(AGP[i]->getOrigen()->getIata()=="AGP"){
            cout<<"Origen: "<<AGP[i]->getOrigen()->getNombre()<<" --Destino: "<<AGP[i]->getDestino()->getNombre()<<endl;
            c1++;
        }
    }
    cout<<"Rutas operadas por Iberia con Origen Malaga: "<<c1<<endl;

    cout<<"================[PRACTICA 4]================"<<endl<<endl;

    cout<<"==============[Vuelos con identificador AEA5201]=============="<<endl;
    std::vector<Vuelo*> aea;
    aea=vu1.buscaVuelos("AEA5201");
    if(!aea.empty()) {
        cout <<"Nombre de la Aerolinea: "<< aea[0]->getAerolinea()->getNombre()<<" | Pais: "<<aea[0]->getAerolinea()->getPais()
        <<" | Iata de Origen: "<<aea[0]->getAeropuertoOrig()->getIata()<<" | Iata de Destino: "<<aea[0]->getAeropuertoDest()->getIata()<<endl;
        cout<<"===[Vuelos]==="<<endl;
        for(int i=0;i<aea.size();i++){
            if(aea[i]->getdatoMeteo().find("Chubascos")!=std::string::npos||aea[i]->getdatoMeteo().find("Lluvia")!=std::string::npos){
                cout<<"Meteorologia: "<<aea[i]->getdatoMeteo()<<" | Fecha: "<<aea[i]->getFecha().cadenaDia()<<endl;
            }
        }
        cout<<"Numero total de vuelos con numero AEA5201: "<<aea.size()<<endl;
    }else{
        cout<<"No existen vuelos con este numero"<<endl;
    }
    cout<<"==============[Vuelos con identificador VLG2021]=============="<<endl;
    std::vector<Vuelo*> vlg;
    vlg=vu1.buscaVuelos("VLG2021");
    if(!vlg.empty()) {
        cout <<"Nombre de la Aerolinea: "<< vlg[0]->getAerolinea()->getNombre()<<" | Pais: "<<vlg[0]->getAerolinea()->getPais()
             <<" | Iata de Origen: "<<vlg[0]->getAeropuertoOrig()->getIata()<<" | Iata de Destino: "<<vlg[0]->getAeropuertoDest()->getIata()<<endl;
        cout<<"===[Vuelos]==="<<endl;
        for(int i=0;i<vlg.size();i++){
            if(vlg[i]->getdatoMeteo().find("Chubascos")!=std::string::npos||vlg[i]->getdatoMeteo().find("Lluvia")!=std::string::npos){
                cout<<"Meteorologia: "<<vlg[i]->getdatoMeteo()<<" | Fecha: "<<vlg[i]->getFecha().cadenaDia()<<endl;
            }
        }
        cout<<"Numero total de vuelos con numero VLG2021: "<<vlg.size()<<endl;
    }else{
        cout<<"No existen vuelos con este numero"<<endl;
    }
    cout<<"==============[Aviones VLG||13/4/18]=============="<<endl;
    std::vector<Vuelo*> vuelosvlg;
    vuelosvlg=vu1.vuelosOperadosPor("VLG",Fecha(13,4,18));
    std::set<std::string> vunicos;
    for(int i=0;i<vuelosvlg.size();i++){
        vunicos.insert(vuelosvlg[i]->getAvion());
    }
    std::set<std::string>::iterator ite;
    for(ite=vunicos.begin();ite!=vunicos.end();ite++){
        cout<<*ite<<endl;
    }
    cout<<"Numero de aviones distintos de ese dia: "<<vunicos.size()<<endl;

    cout<<"Iata de vuelos a Londres: "<<endl;

    std::string vs[]={"LHR","STN","LTN","LGW"};
    for(int i=0;i<4;i++){
        std::set<std::string> iatas=vu1.buscaVuelosDestAerop("ES",vs[i]);
        std::set<std::string>::iterator ites;
        for(ites=iatas.begin();ites!=iatas.end();ites++){
            cout<<vs[i]<< " : "<<(*ites)<<endl;
        }
    }
}catch(const std::exception &e){
    cerr<<e.what()<<endl;
}

    return 0;
}
