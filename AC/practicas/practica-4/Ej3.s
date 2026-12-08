.data
v: .word 7,4,23,12,6,20,17,8,3,10,11,23
.text
lui t0,%hi(v)
li a0,0
li a1,0
addi t0,t0,%lo(v)
li a5,0
li a7,1
bucle:
    lw a1,0,t0
    lw a2,4,t0
    lw a3,8,t0
    lw a4,12,t0
    addi t0,t0,16
    add a0,a0,a1
    beq zero,a1,fin
    addi a5,a5,1
    add a0,a0,a2
    beq zero,a2,fin
    addi a5,a5,1
    add a0,a0,a3
    beq zero,a3,fin
    addi a5,a5,1
    add a0,a0,a4
    beq zero,a4,fin
    addi a5,a5,1
    j bucle
fin:
    div a0,a0,a5
    ecall