cmake_minimum_required(VERSION 3.25)
project(EEDD_pr1b)

set(CMAKE_CXX_STANDARD 17)

add_executable(EEDD_pr1b main.cpp Aeropuerto.cpp Aeropuerto.h UTM.cpp UTM.h
        VuelaFlight.cpp
        VuelaFlight.h
        Ruta.cpp
        Ruta.h
        Aerolinea.cpp
        Aerolinea.h
        Vuelo.cpp Vuelo.h Fecha.cpp Fecha.h THashAerop.cpp THashAerop.h)
