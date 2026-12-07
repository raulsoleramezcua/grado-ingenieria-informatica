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
    //Programa de prueba 1
    /*
    ListaEnlazada<int> lista;
    for(int i=101;i<=200;i++){
        lista.insertaFin(i);
    }
    for(int i=98;i>=1;i--){
        lista.insertaIni(i);
    }
    ListaEnlazada<int>::Iterador ite=lista.iterador();
    while(ite.nodo->dato!=101){
        ite.siguiente();
    }
    lista.inserta(ite,100);
    ListaEnlazada<int>::Iterador ite2=lista.iterador();
    while(ite2.nodo->dato!=98){
        ite2.siguiente();
    }
    lista.insertaDetras(ite2,99);
    cout<<"Primera visualizacion: "<<endl;
    ite=lista.iterador();
    while(!ite.fin()){
        cout<<ite.dato()<<",";
        ite.siguiente();
    }
    for(int i=0;i<10;i++){
        lista.borrarIni();
    }
    for(int i=0;i<10;i++){
        lista.borrarFin();
    }
    ListaEnlazada<int>::Iterador ite3;
    ite=lista.iterador();
    while(!ite.fin()){
        if(ite.dato()%10==0){
            ite3=ite;
            ite3.siguiente();
            lista.borra(ite);
            ite=ite3;
        }else{
            ite.siguiente();
        }
    }
    cout<<endl;
    cout<<"Lista resultante: "<<endl;
    ite=lista.iterador();
    while(!ite.fin()){
        cout<<ite.dato()<<",";
        ite.siguiente();
    }
     */

    //programa de prueba 2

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

    try {
        Ruta ruta1 = vu1.buscarRutaOriDes("BCN", "IST");
        cout << "Hay ruta entre Barcelona y Estambul"<<endl;
    }catch(std::invalid_argument &e){
        std::cerr<<e.what()<<std::endl;
    }

    ListaEnlazada<Ruta*> lista;
    lista=vu1.buscarRutaOrigen("GRX");
    ListaEnlazada<Ruta*>::Iterador ite=lista.iterador();
    if(lista.tama()!=0){
        cout<<"Hay rutas desde GRX a algun aeropuerto ingles: "<<endl;
        while(!ite.fin()){
            if(ite.dato()->getDestino()->getIsopais()=="GB"){
                cout<<"Aerolinea: "<<ite.dato()->getAerolinea()<<" --Origen: "<<ite.dato()->getOrigen()->getNombre()<<" --Destino: "<<ite.dato()->getDestino()->getNombre()<<endl;
            }
            ite.siguiente();
        }
    }else{
        cout<<"No existen rutas desde GRX a algun aeropuerto ingles"<<endl;
    }
    vu1.addNuevaRuta("GRX","CDG","IBE");
    vu1.addNuevaRuta("CDG","GRX","IBE");

    cout<<endl;
    cout<<"Rutas entre España y Portugal: " << endl;
    int cont=0;
    VDinamico<Aeropuerto*> es=vu1.buscarAeropuertoPais("ES");
    for (int i=0; i < es.tamlog(); i++){
        ListaEnlazada<Ruta*> lista3;
        lista3=vu1.buscarRutaOrigen(es[i]->getIata());
        ListaEnlazada<Ruta*>::Iterador iter=lista3.iterador();
        while (!iter.fin()) {
            if (iter.dato()->getDestino()->getIsopais() == "PT") {
                cout<<" Aerolinea: " << iter.dato()->getAerolinea() <<
                     " --Origen: "<<iter.dato()->getDestino()->getNombre()<<
                     " --Destino: "<<iter.dato()->getDestino()->getNombre() << endl;
                cont++;
            }
            iter.siguiente();
        }
    }
    VDinamico<Aeropuerto*> p=vu1.buscarAeropuertoPais("PT");
    for (int i=0; i < p.tamlog(); i++){
        ListaEnlazada<Ruta*> lista2;
        lista2=vu1.buscarRutaOrigen(p[i]->getIata());
        ListaEnlazada<Ruta*>::Iterador it=lista2.iterador();
        while (!it.fin()) {
            if (it.dato()->getDestino()->getIsopais() == "ES"){
                cout<<" Aerolinea: " << it.dato()->getAerolinea() <<
                    " --Origen: "<<it.dato()->getOrigen()->getNombre() <<
                     " --Destino: "<<it.dato()->getDestino()->getNombre() << endl;
                cont++;
            }
            it.siguiente();
        }
    }
    cout << "Rutas entre España y Portugal : " << cont << endl;

}catch(const std::exception &e){
    cerr<<e.what()<<endl;
}
    return 0;
}
