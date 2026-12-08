.data

.text
li a7,1
li a0,0
li a1,1000
li a2,1
bucle:
    nop
    nop
    add a0,a0,a2
    addi a2,a2,1
    addi,a1,a1,-1
    nop
    nop
    blt zero,a1,bucle
termina:
    nop
    ecall