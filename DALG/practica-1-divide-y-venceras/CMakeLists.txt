cmake_minimum_required(VERSION 3.27)
project(pr1 C)

set(CMAKE_C_STANDARD 11)

add_executable(pr1 main.c)
set(LIBRARY_SOURCES
        ivector/ivector.c
)
add_library(ivector ${LIBRARY_SOURCES})
target_include_directories(pr1 PUBLIC ivector)
target_link_libraries(pr1 ivector)
