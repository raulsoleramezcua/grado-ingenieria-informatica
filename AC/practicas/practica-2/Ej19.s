#define LED_MATRIX_0_BASE (0xf0000000)
#define LED_MATRIX_0_SIZE (0x4000)
#define LED_MATRIX_0_WIDTH (0x40)
#define LED_MATRIX_0_HEIGHT (0x40)
j inicio
Matrizblanco: 
    sw a0,0,t0
    addi t0,t0,4
    li a0,0xffffff
    bgt t1,t0,Matrizblanco
    
inicio:
li t0,LED_MATRIX_0_BASE
li t1,LED_MATRIX_0_SIZE
li t2,4
mul t1,t1,t2
add t1,t1,t0
call Matrizblanco
li a7,10
ecall