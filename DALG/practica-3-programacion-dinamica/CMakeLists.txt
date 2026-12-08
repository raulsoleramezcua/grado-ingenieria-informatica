cmake_minimum_required(VERSION 3.27)
project(PD C)

set(CMAKE_C_STANDARD 11)

add_executable(PD main.c fvector/fvector.c ivector/ivector.c imatriz2d/imatriz2d.c)
