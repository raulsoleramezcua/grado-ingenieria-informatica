cmake_minimum_required(VERSION 3.27)
project(telematicas C)

set(CMAKE_C_STANDARD 11)

add_executable(telematicas main.c ivector/ivector.c)
