# EC2 Kafka: broker ZooKeeper + Kafka + kafka-ui. Se crea VACIA a proposito:
# la EP3 evalua que Docker, Compose y el stack Kafka se instalen desde cero y se
# documente cada comando. Pasos en kafka/README.md (a crear durante la entrega).
#
# En produccion los microservicios se conectan via IP privada al puerto 9092
# (listener EXTERNAL del Kafka en esta EC2). Ajustar KAFKA_ADVERTISED_LISTENERS
# al private_ip de esta instancia al levantar el stack en la EC2.
resource "aws_instance" "kafka" {
  ami                    = data.aws_ami.ubuntu_2404.id
  instance_type          = var.kafka_instance_type
  subnet_id              = aws_subnet.public_1.id
  vpc_security_group_ids = [aws_security_group.kafka.id]
  key_name               = aws_key_pair.mesatech.key_name
  iam_instance_profile   = aws_iam_instance_profile.main.name

  user_data = <<-EOT
    #!/bin/bash
    hostnamectl set-hostname mesatech-kafka
  EOT

  root_block_device {
    volume_size = 20
    volume_type = "gp3"
  }

  tags = { Name = "mesatech-kafka" }
}
