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
int main() {
    try {
        VDinamico<Aeropuerto> vc1(0);
        std::ifstream is;
        std::stringstream columnas;
        std::string fila;

        std::string id = "";
        std::string ident = "";
        std::string tipo = "";
        std::string nombre = "";
        std::string latitud_str = "";
        std::string longitud_str = "";
        std::string continente = "";
        std::string iso_pais = "";

        float latitud, longitud;

        is.open("../aeropuertos.csv"); //carpeta de proyecto
        if (is.good()) {

            clock_t t_ini = clock();

            while (getline(is, fila)) {

                //¿Se ha leído una nueva fila?
                if (fila != "") {

                    columnas.str(fila);

                    //formato de fila: id;ident;tipo;nombre;latitud;longitud;continente;iso_pais

                    getline(columnas, id, ';'); //leemos caracteres hasta encontrar y omitir ';'
                    getline(columnas, ident, ';');
                    getline(columnas, tipo, ';');
                    getline(columnas, nombre, ';');
                    getline(columnas, latitud_str, ';');
                    getline(columnas, longitud_str, ';');
                    getline(columnas, continente, ';');
                    getline(columnas, iso_pais, ';');

                    //  Transformamos la latitud y longitud a float
                    latitud = std::stof(latitud_str);
                    longitud = std::stof(longitud_str);
                    Aeropuerto aeroguarda(id, ident, tipo, nombre, latitud, longitud, continente, iso_pais);
                    vc1.inserta(aeroguarda);
                    fila = "";
                    columnas.clear();
                }
            }

            is.close();

            std::cout << "Tiempo lectura: " << ((clock() - t_ini) / (float) CLOCKS_PER_SEC) << " segs." << std::endl;
        } else {
            std::cout << "Error de apertura en archivo" << std::endl;
        }
        cout << "De mayor a menor:" << endl;
        vc1.ordRev();
        for (int i = 0; i < 30; i++) {
            std::cout << vc1[i].getId() << ",";
        }
        cout << endl;
        vc1.ord();
        std::cout << "De menor a mayor:" << endl;
        for (int i = 0; i < 30; i++) {
            std::cout << vc1[i].getId() << ",";
        }
        Aeropuerto b;
        string w[] = {"345166", "6640", "6676", "345364", "6778"};
        cout << endl;
        for (int i = 0; i < 5; i++) {
            unsigned long int pos = 0;
            b.setId(w[i]);
            pos = vc1.busquedaOrd(b);
            cout << b.getId() << " posicion: " << pos << endl;
            b.setId("");
        }
        VDinamico<Aeropuerto> vc2(0);
        for (int i = 0; i < vc1.tamlog(); i++) {
            if (vc1[i].getContinente() == "NA") {
                vc2.inserta(vc1[i]);
            }
        }
        for (int i = 0; i < vc2.tamlog(); i++) {
            unsigned long int pos = 0;
            pos = vc1.busquedaOrd(vc2[i]);
            vc1.borra(pos);
        }
        cout << "Se han borrado " << vc2.tamlog() << " Aeropuertos" << endl;
        cout << "Quedan " << vc1.tamlog() << " Aeropuertos" << endl;
        for (int i = 0; i < 20; i++) {
            cout << vc2[i].getId() << " , ";
        }
    }catch(const std::exception e){
        cout<<&e<<endl;
    }
    return 0;
}
