cmake_minimum_required(VERSION 3.27)
project(voraces C)

set(CMAKE_C_STANDARD 11)

add_executable(voraces main.c)
set(LIBRARY_SOURCES
        imatriz2d/imatriz2d.c
)
add_library(imatriz2d ${LIBRARY_SOURCES})
target_include_directories(voraces PUBLIC imatriz2d)
target_link_libraries(voraces imatriz2d)
set(LIBRARY_SOURCES
        ivector/ivector.c
)
add_library(ivector ${LIBRARY_SOURCES})
target_include_directories(voraces PUBLIC ivector)
target_link_libraries(voraces ivector)
