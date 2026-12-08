.data
v: .word 7,4,23,12,6,20,17,8,3,10,11,23
.text
la t0,v
li a0,0
li a7,1
li a2,0
bucle:
    lw a1,0,t0
    add a0,a0,a1
    addi t0,t0,8
    beq zero,a1,fin
    addi a2,a2,1
    lw a1,4,t0
    add a0,a0,a1
    beq zero,a1,fin
    addi a2,a2,1
    j bucle
fin:
    div a0,a0,a2
    ecall